package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.dto.PagoDTOs.PreferenciaPago;
import com.desarrolloweb.redemprendedora.dto.PagoDTOs.ResultadoPago;
import com.desarrolloweb.redemprendedora.dto.StandResponseDTO;
import com.desarrolloweb.redemprendedora.entity.Stand;
import com.desarrolloweb.redemprendedora.entity.Usuario;
import com.desarrolloweb.redemprendedora.enums.EstadoPago;
import com.desarrolloweb.redemprendedora.exception.BusinessRuleException;
import com.desarrolloweb.redemprendedora.exception.ResourceNotFoundException;
import com.desarrolloweb.redemprendedora.repository.StandRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Pago de stands con Mercado Pago (Checkout Pro). Para pasar a producción solo cambia el access token.
// El access token sale de la variable de entorno MP_ACCESS_TOKEN y nunca se guarda en el código.
@Service
public class PagoService {

    private static final Logger log = LoggerFactory.getLogger(PagoService.class);
    private static final ParameterizedTypeReference<Map<String, Object>> MAPA = new ParameterizedTypeReference<>() {};
    private static final DateTimeFormatter FECHA_MP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSxxx").withZone(ZoneOffset.UTC);

    private final StandRepository standRepository;
    private final StandService standService;
    private final RestClient mercadoPago;
    private final String accessToken;
    private final String notificationUrl;
    private final String frontUrl;

    public PagoService(StandRepository standRepository,
                       StandService standService,
                       @Value("${mp.access-token:}") String accessToken,
                       @Value("${mp.notification-url:}") String notificationUrl,
                       @Value("${app.frontend-url:http://localhost:4200}") String frontUrl) {
        this.standRepository = standRepository;
        this.standService = standService;
        this.accessToken = accessToken;
        this.notificationUrl = notificationUrl;
        this.frontUrl = frontUrl;
        this.mercadoPago = RestClient.builder().baseUrl("https://api.mercadopago.com").build();
    }

    // Crea la "preferencia" de Mercado Pago de un stand reservado y devuelve el link para pagar
    @Transactional
    public PreferenciaPago crearPreferencia(Integer idStand, String emailUsuario) {
        exigirAccessToken();

        Stand stand = standRepository.findById(idStand)
                .orElseThrow(() -> new ResourceNotFoundException("Stand no encontrado con ID: " + idStand));

        Usuario titular = stand.getUsuario();
        if (titular == null || !titular.getEmail().equalsIgnoreCase(emailUsuario)) {
            throw new BusinessRuleException("Solo quien reservó el stand puede pagarlo");
        }
        if (stand.getEstadoPago() != EstadoPago.PENDIENTE) {
            throw new BusinessRuleException("Este stand no tiene un pago pendiente");
        }
        if (stand.getReservadoHasta() != null && stand.getReservadoHasta().isBefore(Instant.now())) {
            throw new BusinessRuleException("El plazo para pagar venció. Volvé a reservar el stand");
        }

        Map<String, Object> item = new HashMap<>();
        item.put("title", "Stand " + stand.getNumeroStand() + " - " + stand.getEvento().getNombre());
        item.put("quantity", 1);
        item.put("currency_id", "ARS");
        item.put("unit_price", stand.getCostoStand());

        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("items", List.of(item));
        // Con esta referencia, cuando Mercado Pago avisa del pago sabemos de qué stand y de quién es
        cuerpo.put("external_reference", idStand + "-" + titular.getIdUsuario());
        cuerpo.put("back_urls", Map.of(
                "success", frontUrl + "/mis-reservas?pago=ok",
                "failure", frontUrl + "/mis-reservas?pago=error",
                "pending", frontUrl + "/mis-reservas?pago=pendiente"));
        // auto_return solo lo acepta Mercado Pago con una URL https
        if (frontUrl.startsWith("https")) {
            cuerpo.put("auto_return", "approved");
        }
        if (!notificationUrl.isBlank()) {
            cuerpo.put("notification_url", notificationUrl);
        }
        // El link de pago vence junto con la reserva
        if (stand.getReservadoHasta() != null) {
            cuerpo.put("expires", true);
            cuerpo.put("expiration_date_to", FECHA_MP.format(stand.getReservadoHasta()));
        }

        Map<String, Object> respuesta;
        try {
            respuesta = mercadoPago.post()
                    .uri("/checkout/preferences")
                    .header("Authorization", "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .body(MAPA);
        } catch (RestClientResponseException e) {
            log.error("Mercado Pago rechazó la preferencia: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new BusinessRuleException("No se pudo iniciar el pago con Mercado Pago. Probá de nuevo en un momento");
        }

        String idPreferencia = texto(respuesta, "id");
        stand.setIdPreferenciaMp(idPreferencia);
        standRepository.save(stand);
        return new PreferenciaPago(idPreferencia, texto(respuesta, "init_point"), texto(respuesta, "sandbox_init_point"));
    }

    // Consulta el pago a Mercado Pago (no se confía en lo que llega por el webhook) y, si está aprobado,
    // confirma el stand. Lo usan el webhook y el botón "verificar" del front.
    public ResultadoPago procesarPago(String idPago) {
        exigirAccessToken();

        Map<String, Object> pago;
        try {
            pago = mercadoPago.get()
                    .uri("/v1/payments/{id}", idPago)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(MAPA);
        } catch (RestClientResponseException e) {
            log.error("No se pudo consultar el pago {}: {} {}", idPago, e.getStatusCode(), e.getResponseBodyAsString());
            throw new BusinessRuleException("No se pudo verificar el pago en Mercado Pago");
        }

        String estado = texto(pago, "status");
        if (!"approved".equals(estado)) {
            return new ResultadoPago(estado, null);
        }

        // external_reference = "idStand-idUsuario"
        String referencia = texto(pago, "external_reference");
        int guion = referencia == null ? -1 : referencia.indexOf('-');
        if (guion < 0) {
            throw new BusinessRuleException("El pago " + idPago + " no tiene una referencia de stand válida");
        }
        try {
            Integer idStand = Integer.valueOf(referencia.substring(0, guion));
            Long idUsuario = Long.valueOf(referencia.substring(guion + 1));
            StandResponseDTO stand = standService.confirmarPago(idStand, idUsuario, idPago);
            return new ResultadoPago(estado, stand);
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("El pago " + idPago + " no tiene una referencia de stand válida");
        }
    }

    private void exigirAccessToken() {
        if (accessToken == null || accessToken.isBlank()) {
            throw new BusinessRuleException("El pago con Mercado Pago no está configurado (falta MP_ACCESS_TOKEN)");
        }
    }

    private static String texto(Map<String, Object> mapa, String clave) {
        Object valor = mapa == null ? null : mapa.get(clave);
        return valor == null ? null : String.valueOf(valor);
    }
}
