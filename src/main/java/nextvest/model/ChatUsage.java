package nextvest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "chat_usage",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "usage_date"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    @Column(name = "queries_count", nullable = false)
    private Integer queriesCount = 0;
}
