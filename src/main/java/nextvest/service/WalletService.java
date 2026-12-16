package nextvest.service;

import nextvest.dto.WalletResponse;
import nextvest.model.User;
import nextvest.model.Wallet;
import nextvest.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.time.ZoneId;

@Service
public class WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletService.class);
    private static final ZoneId BUENOS_AIRES = ZoneId.of("America/Argentina/Buenos_Aires");

    // Saldo virtual con el que arranca cada cuenta.
    public static final double INITIAL_BALANCE = 500000.0;
    // Monto que se suma a todas las cuentas activas cada mes (como una mesada).
    public static final double MONTHLY_AMOUNT = 500000.0;

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public Wallet createWallet(User user) {
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setAvailableBalance(INITIAL_BALANCE);
        wallet.setLastRefillMonth(currentMonth());
        return walletRepository.save(wallet);
    }

    public Wallet getByUserId(Integer userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Billetera no encontrada"));
        // Si el servidor estuvo apagado el día 1, la renovación se pone al día en el primer acceso del mes.
        return refillIfDue(wallet);
    }

    /** El día 1 de cada mes a las 00:00 (hora de Buenos Aires) se suman $ 500.000 a las cuentas activas. */
    @Scheduled(cron = "0 0 0 1 * *", zone = "America/Argentina/Buenos_Aires")
    public void refillAllMonthly() {
        int count = 0;
        for (Wallet wallet : walletRepository.findAll()) {
            if (wallet.getUser() == null || !"ACTIVA".equals(wallet.getUser().getAccountStatus())) continue;
            String before = wallet.getLastRefillMonth();
            refillIfDue(wallet);
            if (!currentMonth().equals(before)) count++;
        }
        log.info("Saldo mensual acreditado a {} cuentas", count);
    }

    /** Solo para la demo: suma el monto mensual a una cuenta, sin esperar al mes siguiente. */
    public Wallet simulateNewMonth(Integer userId) {
        Wallet wallet = getByUserId(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance() + MONTHLY_AMOUNT);
        return walletRepository.save(wallet);
    }

    /** Al activar la cuenta: el saldo inicial cuenta como el de este mes, así no se acredita otro de más al primer acceso. */
    public void markCurrentMonthAsRefilled(Integer userId) {
        walletRepository.findByUserId(userId).ifPresent(wallet -> {
            wallet.setLastRefillMonth(currentMonth());
            walletRepository.save(wallet);
        });
    }

    private Wallet refillIfDue(Wallet wallet) {
        String month = currentMonth();
        if (month.equals(wallet.getLastRefillMonth())) return wallet;
        // Cuentas anteriores a esta función: se marca el mes actual sin acreditar nada.
        if (wallet.getLastRefillMonth() != null) {
            wallet.setAvailableBalance(wallet.getAvailableBalance() + MONTHLY_AMOUNT);
        }
        wallet.setLastRefillMonth(month);
        return walletRepository.save(wallet);
    }

    private String currentMonth() {
        return YearMonth.now(BUENOS_AIRES).toString();
    }

    public Wallet addBalance(Integer userId, Double amount) {
        validateAmount(amount);
        Wallet wallet = getByUserId(userId);
        wallet.setAvailableBalance(wallet.getAvailableBalance() + amount);
        return walletRepository.save(wallet);
    }

    public Wallet deductBalance(Integer userId, Double amount) {
        validateAmount(amount);
        Wallet wallet = getByUserId(userId);
        if (wallet.getAvailableBalance() < amount) {
            throw new RuntimeException("Saldo insuficiente");
        }
        wallet.setAvailableBalance(wallet.getAvailableBalance() - amount);
        return walletRepository.save(wallet);
    }

    public WalletResponse toResponse(Wallet wallet) {
        return new WalletResponse(
                wallet.getId(),
                wallet.getAvailableBalance(),
                wallet.getUser().getId()
        );
    }

    private void validateAmount(Double amount) {
        if (amount == null || !Double.isFinite(amount) || amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El monto debe ser mayor a cero");
        }
    }
}