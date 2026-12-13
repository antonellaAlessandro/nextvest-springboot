package nextvest.service;

import nextvest.exception.BusinessException;
import nextvest.exception.NotFoundException;
import nextvest.model.LegalRepresentative;
import nextvest.model.Order;
import nextvest.model.Position;
import nextvest.model.Role;
import nextvest.model.User;
import nextvest.repository.LegalRepresentativeRepository;
import nextvest.repository.OrderRepository;
import nextvest.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Resumen semanal para el representante legal de cada chico.
 * Sale los viernes a las 16:00 (hora de Buenos Aires) y lleva el valor del portafolio,
 * su resultado sobre lo invertido y las operaciones de los últimos 7 días.
 */
@Service
public class WeeklySummaryService {

    private static final Logger log = LoggerFactory.getLogger(WeeklySummaryService.class);
    private static final Locale AR = Locale.forLanguageTag("es-AR");
    private static final DateTimeFormatter DAY_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final UserRepository userRepository;
    private final LegalRepresentativeRepository representativeRepository;
    private final OrderRepository orderRepository;
    private final PortfolioService portfolioService;
    private final BrevoMailService mailService;

    public WeeklySummaryService(UserRepository userRepository,
                                LegalRepresentativeRepository representativeRepository,
                                OrderRepository orderRepository,
                                PortfolioService portfolioService,
                                BrevoMailService mailService) {
        this.userRepository = userRepository;
        this.representativeRepository = representativeRepository;
        this.orderRepository = orderRepository;
        this.portfolioService = portfolioService;
        this.mailService = mailService;
    }

    /** Todos los viernes a las 16:00. */
    @Scheduled(cron = "0 0 16 * * FRI", zone = "America/Argentina/Buenos_Aires")
    public void sendWeekly() {
        if (!mailService.isConfigured()) {
            log.warn("Resumen semanal omitido: faltan BREVO_API_KEY y/o BREVO_SENDER_EMAIL");
            return;
        }
        int sent = sendToAll();
        log.info("Resumen semanal enviado a {} representantes", sent);
    }

    /** Manda el resumen a todos los chicos con cuenta activa. Devuelve cuántos mails salieron. */
    public int sendToAll() {
        int sent = 0;
        for (User user : userRepository.findAll()) {
            if (user.getRole() != Role.MINOR || !"ACTIVA".equals(user.getAccountStatus())) {
                continue;
            }
            try {
                sendToUser(user.getId());
                sent++;
            } catch (RuntimeException ex) {
                // Si falla uno, los demás se siguen enviando.
                log.error("No se pudo enviar el resumen del usuario {}", user.getId(), ex);
            }
        }
        return sent;
    }

    /** Manda el resumen de un chico. Devuelve el mail al que se envió. */
    public String sendToUser(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        LegalRepresentative rep = representativeRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("El usuario no tiene representante legal cargado"));

        List<Order> weekOrders = lastWeekOrders(userId);
        List<Position> positions = currentPositions(userId);

        String html = buildHtml(user.getName(), rep.getName(), weekOrders, positions);
        String subject = "Resumen semanal de " + user.getName() + " en NextVest";
        mailService.send(rep.getEmail(), rep.getName() + " " + rep.getLastName(), subject, html);
        return rep.getEmail();
    }

    private List<Order> lastWeekOrders(Integer userId) {
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        List<Order> result = new ArrayList<>();
        for (Order o : orderRepository.findByUserIdOrderByDateTimeDesc(userId)) {
            if (!o.getDateTime().isBefore(since)) {
                result.add(o);
            }
        }
        Collections.reverse(result); // de la más vieja a la más nueva
        return result;
    }

    private List<Position> currentPositions(Integer userId) {
        try {
            return portfolioService.getPositions(userId);
        } catch (NotFoundException e) {
            return List.of(); // todavía no tiene portafolio
        }
    }

    private String buildHtml(String childName, String repName, List<Order> orders,
                             List<Position> positions) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style=\"font-family:Arial,Helvetica,sans-serif;color:#222;max-width:560px;margin:0 auto;padding:16px\">");
        sb.append("<h2 style=\"margin:0 0 4px\">Resumen semanal de ").append(esc(childName)).append("</h2>");
        sb.append("<p style=\"margin:0 0 16px;color:#666\">Hola ").append(esc(repName))
                .append(", esto fue lo que pasó esta semana en la cuenta de ").append(esc(childName))
                .append(" en NextVest.</p>");

        // Portafolio: valor actual y resultado sobre lo que se pagó por cada instrumento
        sb.append("<h3 style=\"margin:20px 0 6px\">Portafolio</h3>");
        if (positions.isEmpty()) {
            sb.append("<p>Todavía no tiene inversiones.</p>");
        } else {
            double current = 0;
            double cost = 0;
            for (Position p : positions) {
                Double price = p.getInstrument().getCurrentPrice();
                current += p.getUnits() * (price == null ? p.getAverageBuyPrice() : price);
                cost += p.getUnits() * p.getAverageBuyPrice();
            }
            double diff = current - cost;
            sb.append("<p style=\"margin:0\">Valor actual: <b>").append(money(current)).append("</b></p>");
            if (cost > 0) {
                sb.append("<p style=\"margin:4px 0 0\">Resultado sobre lo invertido: <b>")
                        .append(signed(diff)).append(" (").append(signedPct(diff / cost * 100.0)).append(")</b></p>");
            }
        }

        // Operaciones
        sb.append("<h3 style=\"margin:20px 0 6px\">Operaciones de la semana</h3>");
        if (orders.isEmpty()) {
            sb.append("<p>Esta semana no hubo operaciones.</p>");
        } else {
            sb.append("<table style=\"width:100%;border-collapse:collapse;font-size:14px\">");
            sb.append("<tr style=\"text-align:left;color:#666\"><th style=\"padding:4px 0\">Día</th><th>Operación</th>")
                    .append("<th>Instrumento</th><th style=\"text-align:right\">Cant.</th>")
                    .append("<th style=\"text-align:right\">Total</th></tr>");
            for (Order o : orders) {
                boolean sell = "SELL".equals(o.getType());
                sb.append("<tr style=\"border-top:1px solid #eee\">")
                        .append("<td style=\"padding:6px 0\">").append(o.getDateTime().format(DAY_TIME)).append("</td>")
                        .append("<td>").append(sell ? "Venta" : "Compra").append("</td>")
                        .append("<td>").append(esc(o.getInstrument().getTicker())).append("</td>")
                        .append("<td style=\"text-align:right\">").append(o.getUnits()).append("</td>")
                        .append("<td style=\"text-align:right\">").append(money(o.getTotalAmount())).append("</td>")
                        .append("</tr>");
            }
            sb.append("</table>");
        }

        sb.append("<p style=\"margin:24px 0 0;font-size:12px;color:#888\">NextVest es un simulador educativo: ")
                .append("todos los fondos son virtuales y no se opera con dinero real. ")
                .append("El resultado compara el valor actual con lo que se pagó por cada instrumento.</p>");
        sb.append("</div>");
        return sb.toString();
    }

    private static String money(double v) {
        return "$ " + String.format(AR, "%,.2f", v);
    }

    private static String signed(double v) {
        return (v > 0 ? "+" : v < 0 ? "-" : "") + money(Math.abs(v));
    }

    private static String signedPct(double v) {
        return (v > 0 ? "+" : v < 0 ? "-" : "") + String.format(AR, "%,.2f", Math.abs(v)) + " %";
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
