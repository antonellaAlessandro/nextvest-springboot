package nextvest.service;

import nextvest.dto.RiskProfileResponse;
import nextvest.exception.BusinessException;
import nextvest.exception.NotFoundException;
import nextvest.model.RiskProfile;
import nextvest.model.RiskProfileType;
import nextvest.model.User;
import nextvest.repository.RiskProfileRepository;
import nextvest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class RiskProfileService {

    private static final int QUESTION_COUNT = 6;
    // Repeticiones permitidas del test dentro de una ventana móvil de 12 meses.
    static final int MAX_RETAKES = 3;
    private static final Set<String> VALID_ANSWERS = Set.of("A", "B");

    private final RiskProfileRepository riskProfileRepository;
    private final UserRepository userRepository;

    public RiskProfileService(RiskProfileRepository riskProfileRepository,
                              UserRepository userRepository) {
        this.riskProfileRepository = riskProfileRepository;
        this.userRepository = userRepository;
    }

    public RiskProfile evaluate(Integer userId, List<String> answers) {
        List<String> normalized = normalizeAnswers(answers);
        RiskProfileType type = calculateProfile(normalized);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        RiskProfile profile = riskProfileRepository.findByUserId(userId).orElse(null);
        if (profile == null) {
            // Primer test: no cuenta como repetición.
            profile = new RiskProfile();
            profile.setUser(user);
        } else {
            // Repetición: se descartan las de hace más de 12 meses y se controla el límite.
            List<LocalDate> recent = recentRetakes(profile);
            if (recent.size() >= MAX_RETAKES) {
                LocalDate next = recent.get(0).plusYears(1);
                throw new BusinessException("Ya usaste las " + MAX_RETAKES
                        + " repeticiones del test de los últimos 12 meses. Vas a poder repetirlo de nuevo el "
                        + next.getDayOfMonth() + "/" + next.getMonthValue() + "/" + next.getYear() + ".");
            }
            recent.add(LocalDate.now());
            profile.setRetakeDates(recent);
        }

        profile.setType(type);
        profile.setEvaluationDate(LocalDate.now());
        profile.setAnswers(normalized);

        return riskProfileRepository.save(profile);
    }

    public RiskProfile getByUserId(Integer userId) {
        return riskProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(
                        "Todavía no hiciste el test de perfil de inversor"));
    }

    public RiskProfile getByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        return riskProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException(
                        "Todavía no hiciste el test de perfil de inversor"));
    }

    // El test tiene QUESTION_COUNT preguntas y cada respuesta es A o B.
    private List<String> normalizeAnswers(List<String> answers) {
        if (answers == null || answers.size() != QUESTION_COUNT) {
            throw new BusinessException(
                    "Respondé las " + QUESTION_COUNT + " preguntas del test");
        }
        List<String> normalized = new ArrayList<>();
        for (String answer : answers) {
            normalized.add(answer == null ? "" : answer.trim().toUpperCase());
        }
        if (!VALID_ANSWERS.containsAll(normalized)) {
            throw new BusinessException("Las respuestas del test deben ser A o B");
        }
        return normalized;
    }

    // A = opción cautelosa. Con la mitad o más de respuestas A, el perfil es conservador.
    private RiskProfileType calculateProfile(List<String> answers) {
        long conservativeCount = answers.stream()
                .filter("A"::equals)
                .count();

        if (conservativeCount * 2 >= answers.size()) {
            return RiskProfileType.CONSERVATIVE;
        }
        return RiskProfileType.MODERATE;
    }

    // Repeticiones de los últimos 12 meses, de la más vieja a la más nueva.
    private List<LocalDate> recentRetakes(RiskProfile profile) {
        LocalDate limit = LocalDate.now().minusYears(1);
        List<LocalDate> recent = new ArrayList<>();
        if (profile.getRetakeDates() != null) {
            for (LocalDate d : profile.getRetakeDates()) {
                if (d.isAfter(limit)) recent.add(d);
            }
        }
        recent.sort(null);
        return recent;
    }

    public RiskProfileResponse toResponse(RiskProfile profile) {
        List<LocalDate> recent = recentRetakes(profile);
        int left = Math.max(0, MAX_RETAKES - recent.size());
        LocalDate next = left == 0 ? recent.get(0).plusYears(1) : null;
        return new RiskProfileResponse(
                profile.getId(),
                profile.getType(),
                profile.getEvaluationDate(),
                profile.getAnswers(),
                profile.getUser().getId(),
                left,
                next
        );
    }
}