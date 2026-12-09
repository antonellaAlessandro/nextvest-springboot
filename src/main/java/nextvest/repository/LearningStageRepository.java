package nextvest.repository;

import nextvest.model.LearningStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningStageRepository extends JpaRepository<LearningStage, Integer> {
    List<LearningStage> findByUserId(Integer userId);
    boolean existsByUserIdAndStage(Integer userId, Integer stage);
    void deleteByUserId(Integer userId);
}
