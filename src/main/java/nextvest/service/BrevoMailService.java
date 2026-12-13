package nextvest.service;

import nextvest.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * Envía mails por la API de Brevo (POST /v3/smtp/email).
 * Las credenciales se leen de variables de entorno; nunca van en el código:
 *   BREVO_API_KEY       la clave de la API
 *   BREVO_SENDER_EMAIL  el mail remitente, ya verificado en Brevo
 *   BREVO_SENDER_NAME   el nombre que se ve como remitente (opcional, por defecto NextVest)
 */
@Service
public class BrevoMailService {

    private static final Logger log = LoggerFactory.getLogger(BrevoMailService.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String senderEmail;
    private final String senderName;

    public BrevoMailService(@Value("${BREVO_API_KEY:}") String apiKey,
                            @Value("${BREVO_SENDER_EMAIL:}") String senderEmail,
                            @Value("${BREVO_SENDER_NAME:NextVest}") String senderName) {
        this.apiKey = apiKey == null ? "" : apiKey.strip();
        this.senderEmail = senderEmail == null ? "" : senderEmail.strip();
        this.senderName = senderName;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com")
                .build();
    }

    public boolean isConfigured() {
        return !apiKey.isBlank() && !senderEmail.isBlank();
    }

    public void send(String toEmail, String toName, String subject, String htmlContent) {
        if (!isConfigured()) {
            log.error("Faltan las variables de entorno BREVO_API_KEY y/o BREVO_SENDER_EMAIL");
            throw new BusinessException("El envío de mails no está configurado todavía");
        }
        Map<String, Object> body = Map.of(
                "sender", Map.of("name", senderName, "email", senderEmail),
                "to", List.of(Map.of("email", toEmail, "name", toName)),
                "subject", subject,
                "htmlContent", htmlContent
        );
        try {
            restClient.post()
                    .uri("/v3/smtp/email")
                    .header("api-key", apiKey)
                    .header("accept", "application/json")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            log.error("Brevo rechazó el envío o no respondió", ex);
            throw new BusinessException("No pudimos enviar el mail en este momento. Intentá de nuevo más tarde");
        }
    }
}
