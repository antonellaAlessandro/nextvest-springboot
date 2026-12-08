package nextvest.repository;

import nextvest.model.ChatUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ChatUsageRepository extends JpaRepository<ChatUsage, Integer> {
    Optional<ChatUsage> findByUserIdAndUsageDate(Integer userId, LocalDate usageDate);
}
