package nextvest.controller;

import nextvest.service.WeeklySummaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Solo para administradores (SecurityConfig ya exige ROLE_ADMIN en /api/admin/**).
// Sirve para probar el resumen sin esperar al viernes.
@RestController
@RequestMapping("/api/admin/weekly-summary")
public class WeeklySummaryController {

    private final WeeklySummaryService weeklySummaryService;

    public WeeklySummaryController(WeeklySummaryService weeklySummaryService) {
        this.weeklySummaryService = weeklySummaryService;
    }

    /** Envía el resumen de un solo chico a su representante. */
    @PostMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> sendOne(@PathVariable Integer userId) {
        String to = weeklySummaryService.sendToUser(userId);
        return ResponseEntity.ok(Map.of("sentTo", to));
    }

    /** Envía el resumen de todos los chicos con cuenta activa. */
    @PostMapping("/run")
    public ResponseEntity<Map<String, Object>> sendAll() {
        return ResponseEntity.ok(Map.of("sent", weeklySummaryService.sendToAll()));
    }
}
