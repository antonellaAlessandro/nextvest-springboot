package nextvest.controller;

import nextvest.model.Wallet;
import nextvest.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Solo para administradores (SecurityConfig ya exige ROLE_ADMIN en /api/admin/**).
// Sirve para mostrar en la demo la renovación mensual del saldo sin esperar al mes siguiente.
@RestController
@RequestMapping("/api/admin/wallets")
public class AdminWalletController {

    private final WalletService walletService;

    public AdminWalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/user/{userId}/simulate-new-month")
    public ResponseEntity<Map<String, Object>> simulateNewMonth(@PathVariable Integer userId) {
        Wallet wallet = walletService.simulateNewMonth(userId);
        return ResponseEntity.ok(Map.of(
                "added", WalletService.MONTHLY_AMOUNT,
                "balance", wallet.getAvailableBalance()));
    }
}
