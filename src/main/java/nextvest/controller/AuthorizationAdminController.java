package nextvest.controller;

import nextvest.service.AuthorizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Solo para administradores (SecurityConfig ya exige ROLE_ADMIN en /api/admin/**).
@RestController
@RequestMapping("/api/admin/users")
public class AuthorizationAdminController {

    private final AuthorizationService authorizationService;

    public AuthorizationAdminController(AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    /** Genera un token nuevo y vuelve a mandar el mail de autorización al representante. */
    @PostMapping("/{userId}/resend-authorization")
    public ResponseEntity<Map<String, Object>> resend(@PathVariable Integer userId) {
        String to = authorizationService.resendAuthorizationEmail(userId);
        return ResponseEntity.ok(Map.of("sentTo", to));
    }
}
