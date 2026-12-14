package nextvest.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "wallet")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "available_balance", nullable = false)
    private Double availableBalance;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Último mes (formato 2026-12) en que se acreditó el saldo mensual. Evita acreditar dos veces en el mismo mes.
    @Column(name = "last_refill_month", length = 7)
    private String lastRefillMonth;
}