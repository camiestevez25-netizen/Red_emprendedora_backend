package com.desarrolloweb.redemprendedora.service;

import com.desarrolloweb.redemprendedora.exception.BusinessRuleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;

/**
 * Sube y borra fotos en Cloudinary usando su API por HTTPS (igual que los mails con Brevo),
 * así no hace falta agregar ninguna librería.
 * Cada pedido va "firmado": una huella SHA-1 de los datos + el API secret, para que Cloudinary
 * sepa que viene de nosotras. El secret nunca viaja, solo la firma.
 */
@Service
public class CloudinaryService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryService.class);

    // Resultado de subir una foto: el link para mostrarla y el código para borrarla
    public record FotoSubida(String url, String idPublico) {}

    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final RestClient cloudinary;

    public CloudinaryService(@Value("${cloudinary.cloud-name}") String cloudName,
                             @Value("${cloudinary.api-key}") String apiKey,
                             @Value("${cloudinary.api-secret}") String apiSecret) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;

        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(http);
        fabrica.setReadTimeout(Duration.ofSeconds(60)); // subir una foto puede tardar un poco
        this.cloudinary = RestClient.builder()
                .baseUrl("https://api.cloudinary.com/v1_1/" + cloudName + "/image")
                .requestFactory(fabrica)
                .build();
    }

    // POST /image/upload: sube la foto a la carpeta indicada y devuelve su link
    public FotoSubida subir(MultipartFile archivo, String carpeta) {
        verificarConfiguracion();
        String timestamp = String.valueOf(Instant.now().getEpochSecond());

        MultiValueMap<String, Object> datos = new LinkedMultiValueMap<>();
        datos.add("file", comoRecurso(archivo));
        datos.add("folder", carpeta);
        datos.add("timestamp", timestamp);
        datos.add("api_key", apiKey);
        // Los parámetros se firman en orden alfabético: folder, timestamp
        datos.add("signature", firmar("folder=" + carpeta + "&timestamp=" + timestamp));

        try {
            Map<?, ?> respuesta = cloudinary.post()
                    .uri("/upload")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(datos)
                    .retrieve()
                    .body(Map.class);
            if (respuesta == null || respuesta.get("secure_url") == null) {
                throw new BusinessRuleException("No se pudo subir la foto. Probá de nuevo.");
            }
            return new FotoSubida((String) respuesta.get("secure_url"), (String) respuesta.get("public_id"));
        } catch (RestClientException e) {
            log.error("Error subiendo foto a Cloudinary: {}", e.getMessage());
            throw new BusinessRuleException("No se pudo subir la foto. Probá de nuevo.");
        }
    }

    // POST /image/destroy: borra la foto de Cloudinary. Si falla, solo lo anota (la foto ya no se muestra)
    public void borrar(String idPublico) {
        if (!estaConfigurado() || idPublico == null) return;
        String timestamp = String.valueOf(Instant.now().getEpochSecond());

        MultiValueMap<String, Object> datos = new LinkedMultiValueMap<>();
        datos.add("public_id", idPublico);
        datos.add("timestamp", timestamp);
        datos.add("api_key", apiKey);
        datos.add("signature", firmar("public_id=" + idPublico + "&timestamp=" + timestamp));

        try {
            cloudinary.post()
                    .uri("/destroy")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(datos)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("No se pudo borrar de Cloudinary la foto {}: {}", idPublico, e.getMessage());
        }
    }

    private boolean estaConfigurado() {
        return !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();
    }

    private void verificarConfiguracion() {
        if (!estaConfigurado()) {
            log.warn("Faltan CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY o CLOUDINARY_API_SECRET en el .env");
            throw new BusinessRuleException("La subida de fotos no está configurada todavía.");
        }
    }

    // Firma de Cloudinary: SHA-1 de "parametros + api_secret", en hexadecimal
    private String firmar(String parametros) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] huella = sha1.digest((parametros + apiSecret).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(huella);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 no disponible", e);
        }
    }

    // El archivo tiene que ir con nombre para que se mande como archivo en el multipart
    private ByteArrayResource comoRecurso(MultipartFile archivo) {
        try {
            String nombre = archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "foto";
            return new ByteArrayResource(archivo.getBytes()) {
                @Override
                public String getFilename() {
                    return nombre;
                }
            };
        } catch (IOException e) {
            throw new BusinessRuleException("No se pudo leer la foto.");
        }
    }
}
