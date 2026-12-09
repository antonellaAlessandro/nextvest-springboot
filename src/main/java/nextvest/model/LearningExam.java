package nextvest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Estado del examen final de cada usuario: una sola fila por usuario.
@Entity
@Table(name = "learning_exam",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LearningExam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private Boolean passed = false;

    @Column(nullable = false)
    private Integer attempts = 0;

    @Column(name = "last_score")
    private Integer lastScore;

    @Column(name = "passed_at")
    private LocalDateTime passedAt;
}
