package nextvest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Una fila por etapa completada de la ruta de aprendizaje.
@Entity
@Table(name = "learning_stage",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "stage"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LearningStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private Integer stage;

    @Column(name = "completed_at", nullable = false)
    private LocalDateTime completedAt;
}
