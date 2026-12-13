package nextvest.service;

import nextvest.model.AuthorizationToken;
import nextvest.model.LegalRepresentative;
import nextvest.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * Arma y envía los mails de la autorización de cuenta:
 * - al representante legal, con el link (token de 48 horas) para aceptar o rechazar;
 * - al chico, cuando el representante decide.
 *
 * El link apunta al front. Su dirección sale de la variable de entorno FRONTEND_URL
 * (por defecto http://localhost:5173; en producción, la dirección de Vercel).
 */
@Service
public class AuthorizationMailService {

    private static final DateTimeFormatter EXPIRATION = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

    private final BrevoMailService mailService;
    private final String frontendUrl;

    public AuthorizationMailService(BrevoMailService mailService,
                                    @Value("${FRONTEND_URL:http://localhost:5173}") String frontendUrl) {
        this.mailService = mailService;
        String url = frontendUrl == null ? "" : frontendUrl.strip();
        this.frontendUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    /** Pedido de autorización para el representante legal. */
    public void sendRequest(User user, LegalRepresentative rep, AuthorizationToken token) {
        String link = frontendUrl + "/autorizar/" + token.getUuid();
        String child = user.getName() + " " + user.getLastName();
        String age = user.getBirthDate() != null
                ? " (" + Period.between(user.getBirthDate(), LocalDate.now()).getYears() + " años)"
                : "";

        StringBuilder sb = new StringBuilder();
        sb.append(open());
        sb.append("<h2 style=\"margin:0 0 12px\">Autorización de cuenta en NextVest</h2>");
        sb.append("<p>Hola ").append(esc(rep.getName())).append(",</p>");
        sb.append("<p><b>").append(esc(child)).append("</b>").append(age)
                .append(" se registró en NextVest, un simulador educativo de inversiones para adolescentes, ")
                .append("y te indicó como su representante legal. Para que pueda usar la cuenta, ")
                .append("necesitamos que la autorices.</p>");
        sb.append("<p>NextVest es solo un simulador: todos los fondos son virtuales y no se opera con dinero real.</p>");
        sb.append(button(link, "Revisar y decidir"));
        sb.append("<p style=\"font-size:13px;color:#666\">Desde ese link podés aceptar o rechazar la cuenta. ")
                .append("Vence el ").append(token.getExpiration().format(EXPIRATION)).append(" (48 horas desde el registro).</p>");
        sb.append("<p style=\"font-size:13px;color:#666\">Si el botón no funciona, copiá esta dirección en el navegador:<br>")
                .append(esc(link)).append("</p>");
        sb.append("<p style=\"font-size:13px;color:#666\">Si no reconocés este registro, podés ignorar este mail o rechazar la cuenta desde el link.</p>");
        sb.append(close());

        mailService.send(rep.getEmail(), rep.getName() + " " + rep.getLastName(),
                "Autorizá la cuenta de " + user.getName() + " en NextVest", sb.toString());
    }

    /** Aviso al chico cuando su representante aceptó o rechazó la cuenta. */
    public void sendDecision(User user, boolean approved) {
        StringBuilder sb = new StringBuilder();
        sb.append(open());
        sb.append("<p>Hola ").append(esc(user.getName())).append(",</p>");
        if (approved) {
            sb.append("<h2 style=\"margin:0 0 12px\">Tu cuenta fue autorizada</h2>");
            sb.append("<p>Tu representante legal autorizó tu cuenta de NextVest. Ya podés ingresar, ")
                    .append("hacer el test de perfil de inversor y empezar la ruta de aprendizaje.</p>");
            sb.append(button(frontendUrl + "/login", "Ingresar a NextVest"));
        } else {
            sb.append("<h2 style=\"margin:0 0 12px\">Tu cuenta no fue autorizada</h2>");
            sb.append("<p>Tu representante legal rechazó la solicitud, así que la cuenta no se activó. ")
                    .append("Si creés que fue un error, hablalo con tu representante.</p>");
        }
        sb.append(close());

        mailService.send(user.getEmail(), user.getName(),
                approved ? "Tu cuenta de NextVest fue autorizada" : "Tu cuenta de NextVest no fue autorizada",
                sb.toString());
    }

    private static String open() {
        return "<div style=\"font-family:Arial,Helvetica,sans-serif;color:#222;max-width:560px;margin:0 auto;padding:16px;line-height:1.5\">";
    }

    private static String close() {
        return "<p style=\"margin:24px 0 0;font-size:12px;color:#888\">NextVest es un simulador educativo: "
                + "todos los fondos son virtuales y no se opera con dinero real.</p></div>";
    }

    private static String button(String url, String label) {
        return "<p style=\"margin:20px 0\"><a href=\"" + esc(url) + "\" style=\"background:#9a5b94;color:#fff;"
                + "padding:12px 22px;border-radius:8px;text-decoration:none;display:inline-block\">"
                + esc(label) + "</a></p>";
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
