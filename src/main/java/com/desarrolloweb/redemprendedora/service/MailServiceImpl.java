package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.entity.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.HtmlUtils;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manda los mails con la API de Brevo (POST https://api.brevo.com/v3/smtp/email).
 * Usamos la API por HTTPS y no SMTP porque Railway bloquea SMTP en el plan gratis.
 */
@Service
public class MailServiceImpl implements MailService {

    private static final Logger log = LoggerFactory.getLogger(MailServiceImpl.class);
    private static final String URL_BREVO = "https://api.brevo.com/v3";

    private final RestClient brevo;
    private final String apiKey;
    private final String remitenteEmail;
    private final String remitenteNombre;
    private final String frontendUrl;

    public MailServiceImpl(@Value("${app.mail.brevo-api-key}") String apiKey,
                           @Value("${app.mail.remitente-email}") String remitenteEmail,
                           @Value("${app.mail.remitente-nombre}") String remitenteNombre,
                           @Value("${app.frontend-url}") String frontendUrl) {
        this.apiKey = apiKey;
        this.remitenteEmail = remitenteEmail;
        this.remitenteNombre = remitenteNombre;
        this.frontendUrl = frontendUrl;

        // Tiempos maximos para no dejar colgado el hilo si Brevo no responde
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(http);
        fabrica.setReadTimeout(Duration.ofSeconds(15));
        this.brevo = RestClient.builder().baseUrl(URL_BREVO).requestFactory(fabrica).build();
    }

    @Async
    @Override
    public void enviar(String para, String asunto, String html) {
        if (apiKey == null || apiKey.isBlank() || remitenteEmail == null || remitenteEmail.isBlank()) {
            log.warn("Mail '{}' a {} NO enviado: faltan BREVO_API_KEY o MAIL_FROM_EMAIL en el .env", asunto, para);
            return;
        }
        // Formato que pide Brevo: remitente, destinatarios, asunto y contenido HTML
        Map<String, Object> cuerpo = Map.of(
                "sender", Map.of("name", remitenteNombre, "email", remitenteEmail),
                "to", List.of(Map.of("email", para)),
                "subject", asunto,
                "htmlContent", html);
        try {
            brevo.post()
                    .uri("/smtp/email")
                    .header("api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Mail '{}' enviado a {}", asunto, para);
        } catch (RestClientResponseException e) {
            // Brevo explica el error en la respuesta (ej: remitente no verificado, api key invalida)
            log.error("Brevo rechazo el mail '{}' a {}: {} {}", asunto, para,
                    e.getStatusCode(), e.getResponseBodyAsString());
        } catch (Exception e) {
            // No cortamos la operacion por un mail que no salio
            log.error("No se pudo enviar el mail '{}' a {}: {}", asunto, para, e.getMessage());
        }
    }

    @Async // se llaman desde otros servicios; enviar() adentro corre en este mismo hilo
    @Override
    public void enviarBienvenida(Usuario usuario) {
        String html = armarPlantilla(
                "¡Bienvenida a Red Emprendedora, " + usuario.getNombre() + "!",
                new String[]{
                        "Tu cuenta ya está creada. Desde ahora podés ver las ferias, reservar tu stand "
                                + "o publicar tus propias ferias si sos organizadora.",
                        "Ingresá con el mail " + usuario.getEmail() + " y la contraseña que elegiste."
                },
                "Ir a Red Emprendedora", frontendUrl + "/login");
        enviar(usuario.getEmail(), "¡Bienvenida a Red Emprendedora!", html);
    }

    @Async // se llaman desde otros servicios; enviar() adentro corre en este mismo hilo
    @Override
    public void enviarRecuperacionContrasena(Usuario usuario, String link, long minutosValidez) {
        String html = armarPlantilla(
                "Recuperá tu contraseña",
                new String[]{
                        "Hola " + usuario.getNombre() + ", recibimos un pedido para cambiar la contraseña de tu cuenta.",
                        "El link sirve una sola vez y vence en " + minutosValidez + " minutos.",
                        "Si no lo pediste vos, ignorá este mail: tu contraseña no cambia."
                },
                "Elegir contraseña nueva", link);
        enviar(usuario.getEmail(), "Recuperá tu contraseña de Red Emprendedora", html);
    }

    @Async // se llaman desde otros servicios; enviar() adentro corre en este mismo hilo
    @Override
    public void enviarContrasenaCambiada(Usuario usuario) {
        String html = armarPlantilla(
                "Tu contraseña cambió",
                new String[]{
                        "Hola " + usuario.getNombre() + ", te avisamos que la contraseña de tu cuenta se cambió recién.",
                        "Si no fuiste vos, pedí un link nuevo desde \"Olvidé mi contraseña\" para recuperar tu cuenta."
                },
                "Iniciar sesión", frontendUrl + "/login");
        enviar(usuario.getEmail(), "Tu contraseña de Red Emprendedora cambió", html);
    }

    @Async // se llaman desde otros servicios; enviar() adentro corre en este mismo hilo
    @Override
    public void enviarFeriaCancelada(String para, String nombre, String nombreFeria, String cuandoYDonde,
                                     List<Integer> numerosStand) {
        String reservas = numerosStand.size() == 1
                ? "Tenías reservado el stand " + numerosStand.get(0) + ". Esa reserva ya no tiene efecto."
                : "Tenías reservados los stands " + unirConY(numerosStand) + ". Esas reservas ya no tienen efecto.";
        String html = armarPlantilla(
                "Se canceló \"" + nombreFeria + "\"",
                new String[]{
                        "Hola " + nombre + ", te avisamos que la organizadora canceló la feria \""
                                + nombreFeria + "\", que se iba a hacer " + cuandoYDonde + ".",
                        reservas,
                        "Si ya habías pagado, comunicate con la organizadora para coordinar la devolución."
                },
                "Ver otras ferias", frontendUrl + "/ferias");
        enviar(para, "Se canceló \"" + nombreFeria + "\"", html);
    }

    // [3] -> "3" ; [3, 5] -> "3 y 5" ; [3, 5, 8] -> "3, 5 y 8"
    private String unirConY(List<Integer> numeros) {
        String primeros = numeros.subList(0, numeros.size() - 1).stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
        return primeros + " y " + numeros.get(numeros.size() - 1);
    }

    @Override
    public String armarPlantilla(String titulo, String[] parrafos, String textoBoton, String linkBoton) {
        StringBuilder cuerpo = new StringBuilder();
        for (String parrafo : parrafos) {
            cuerpo.append("<p style=\"margin:0 0 14px;font-size:15px;line-height:1.5;color:#302F29;\">")
                    .append(HtmlUtils.htmlEscape(parrafo))
                    .append("</p>");
        }
        String boton = "";
        if (textoBoton != null && linkBoton != null) {
            String link = HtmlUtils.htmlEscape(linkBoton);
            boton = "<p style=\"margin:24px 0 8px;\"><a href=\"" + link + "\" style=\"background:#365B47;"
                    + "color:#FBF9F4;text-decoration:none;padding:12px 22px;border-radius:8px;"
                    + "font-weight:bold;display:inline-block;\">" + HtmlUtils.htmlEscape(textoBoton) + "</a></p>"
                    + "<p style=\"margin:12px 0 0;font-size:12px;color:#706F64;\">Si el botón no funciona, "
                    + "copiá este link en el navegador:<br><span style=\"word-break:break-all;\">" + link + "</span></p>";
        }
        return "<!DOCTYPE html><html><body style=\"margin:0;padding:24px;background:#F4F1E8;"
                + "font-family:Arial,Helvetica,sans-serif;\">"
                + "<table role=\"presentation\" width=\"100%\" style=\"max-width:560px;margin:0 auto;"
                + "background:#FBF9F4;border:1px solid #DDD8CB;border-radius:12px;\"><tr><td style=\"padding:28px;\">"
                + "<p style=\"margin:0 0 18px;font-size:13px;letter-spacing:1px;color:#718B72;font-weight:bold;\">"
                + "RED EMPRENDEDORA</p>"
                + "<h1 style=\"margin:0 0 18px;font-size:22px;color:#365B47;\">" + HtmlUtils.htmlEscape(titulo) + "</h1>"
                + cuerpo + boton
                + "</td></tr></table>"
                + "<p style=\"text-align:center;font-size:12px;color:#706F64;margin-top:16px;\">"
                + "Este mail se envió automáticamente, no hace falta responderlo.</p>"
                + "</body></html>";
    }
}
