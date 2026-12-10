package com.desarrolloweb.redemprendedora.controller;

import com.desarrolloweb.redemprendedora.dto.PagoDTOs.PreferenciaPago;
import com.desarrolloweb.redemprendedora.dto.PagoDTOs.ResultadoPago;
import com.desarrolloweb.redemprendedora.exception.BusinessRuleException;
import com.desarrolloweb.redemprendedora.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private static final Logger log = LoggerFactory.getLogger(PagoController.class);

    private final PagoService pagoService;

    // POST /api/pagos/stand/{id}/preferencia -> link de Mercado Pago para pagar el stand reservado
    @PostMapping("/stand/{idStand}/preferencia")
    public ResponseEntity<PreferenciaPago> crearPreferencia(@PathVariable Integer idStand,
                                                            Authentication authentication) {
        return ResponseEntity.ok(pagoService.crearPreferencia(idStand, authentication.getName()));
    }

    // GET /api/pagos/verificar?payment_id=123 -> el front lo llama al volver de Mercado Pago.
    // Sirve de respaldo si el webhook no llega (por ejemplo, probando en local)
    @GetMapping("/verificar")
    public ResponseEntity<ResultadoPago> verificar(@RequestParam("payment_id") String idPago) {
        return ResponseEntity.ok(pagoService.procesarPago(idPago));
    }

    // POST /api/pagos/webhook -> aviso de Mercado Pago (público). Siempre responde 200 para que no reintente
    // sin parar; la información real se consulta a Mercado Pago, no se toma de este aviso.
    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(@RequestParam Map<String, String> parametros,
                                        @RequestBody(required = false) Map<String, Object> cuerpo) {
        String tipo = parametros.getOrDefault("type", parametros.get("topic"));
        String idPago = parametros.getOrDefault("data.id", parametros.get("id"));

        if (cuerpo != null) {
            if (tipo == null && cuerpo.get("type") != null) {
                tipo = String.valueOf(cuerpo.get("type"));
            }
            if (idPago == null && cuerpo.get("data") instanceof Map<?, ?> datos && datos.get("id") != null) {
                idPago = String.valueOf(datos.get("id"));
            }
        }

        if ("payment".equals(tipo) && idPago != null) {
            try {
                pagoService.procesarPago(idPago);
            } catch (BusinessRuleException e) {
                // Por ejemplo, pagó después de que el stand se liberó: hay que devolverlo desde Mercado Pago
                log.warn("Webhook de pago {} no aplicado: {}", idPago, e.getMessage());
            } catch (RuntimeException e) {
                log.error("Error procesando el webhook del pago {}", idPago, e);
            }
        }
        return ResponseEntity.ok().build();
    }
}
