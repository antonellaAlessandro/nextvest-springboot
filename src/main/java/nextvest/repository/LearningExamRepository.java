package nextvest.repository;

import nextvest.model.LearningExam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LearningExamRepository extends JpaRepository<LearningExam, Integer> {
    Optional<LearningExam> findByUserId(Integer userId);
}
