package nextvest.service;

import nextvest.dto.ExamQuestionResponse;
import nextvest.dto.ExamResultResponse;
import nextvest.dto.LearningStatusResponse;
import nextvest.exception.BusinessException;
import nextvest.model.LearningExam;
import nextvest.model.LearningStage;
import nextvest.repository.LearningExamRepository;
import nextvest.repository.LearningStageRepository;
import nextvest.repository.OrderRepository;
import nextvest.repository.RiskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
public class LearningService {

    public static final int TOTAL_STAGES = 5;
    public static final int PROFILE_STAGE = 3;
    public static final int REQUIRED_SCORE = 7;

    private final LearningStageRepository stageRepository;
    private final LearningExamRepository examRepository;
    private final OrderRepository orderRepository;
    private final RiskProfileRepository riskProfileRepository;

    public LearningService(LearningStageRepository stageRepository,
                           LearningExamRepository examRepository,
                           OrderRepository orderRepository,
                           RiskProfileRepository riskProfileRepository) {
        this.stageRepository = stageRepository;
        this.examRepository = examRepository;
        this.orderRepository = orderRepository;
        this.riskProfileRepository = riskProfileRepository;
    }

    public LearningStatusResponse getStatus(Integer userId) {
        List<Integer> completed = stageRepository.findByUserId(userId).stream()
                .map(LearningStage::getStage)
                .sorted(Comparator.naturalOrder())
                .toList();
        LearningExam exam = examRepository.findByUserId(userId).orElse(null);
        boolean passed = exam != null && Boolean.TRUE.equals(exam.getPassed());

        return new LearningStatusResponse(
                completed,
                TOTAL_STAGES,
                riskProfileRepository.existsByUserId(userId),
                completed.size() == TOTAL_STAGES,
                passed,
                isEnabled(userId),
                exam == null ? 0 : exam.getAttempts(),
                exam == null ? null : exam.getLastScore(),
                REQUIRED_SCORE
        );
    }

    // Puede operar quien aprobó el examen, o quien ya tenía operaciones
    // antes de que existiera la ruta (usuarios previos).
    public boolean isEnabled(Integer userId) {
        boolean passed = examRepository.findByUserId(userId)
                .map(e -> Boolean.TRUE.equals(e.getPassed()))
                .orElse(false);
        return passed || orderRepository.existsByUserId(userId);
    }

    public void requireEnabled(Integer userId) {
        if (!isEnabled(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Completá la ruta de aprendizaje y aprobá el examen para operar");
        }
    }

    @Transactional
    public LearningStatusResponse completeStage(Integer userId, int stage) {
        if (stage < 1 || stage > TOTAL_STAGES) {
            throw new BusinessException("La etapa no existe");
        }
        if (stageRepository.existsByUserIdAndStage(userId, stage)) {
            return getStatus(userId);
        }
        if (stage > 1 && !stageRepository.existsByUserIdAndStage(userId, stage - 1)) {
            throw new BusinessException("Completá primero la etapa " + (stage - 1));
        }
        if (stage == PROFILE_STAGE && !riskProfileRepository.existsByUserId(userId)) {
            throw new BusinessException(
                    "Hacé el test de perfil de inversor para completar esta etapa");
        }

        LearningStage done = new LearningStage();
        done.setUserId(userId);
        done.setStage(stage);
        done.setCompletedAt(LocalDateTime.now());
        stageRepository.save(done);
        return getStatus(userId);
    }

    public List<ExamQuestionResponse> getExamQuestions() {
        List<ExamQuestionResponse> list = new ArrayList<>();
        for (int i = 0; i < ExamBank.QUESTIONS.size(); i++) {
            ExamBank.Question q = ExamBank.QUESTIONS.get(i);
            // Las opciones salen en otro orden cada vez. Cada una conserva su id (A, B o C),
            // y la corrección se hace por id, así que el orden en pantalla no afecta el puntaje.
            List<ExamQuestionResponse.Option> options = new ArrayList<>(q.options());
            Collections.shuffle(options);
            list.add(new ExamQuestionResponse(i + 1, q.text(), options));
        }
        return list;
    }

    @Transactional
    public ExamResultResponse submitExam(Integer userId, List<String> answers) {
        int total = ExamBank.QUESTIONS.size();
        if (answers == null || answers.size() != total) {
            throw new BusinessException("Respondé las " + total + " preguntas");
        }

        LearningExam exam = examRepository.findByUserId(userId).orElseGet(() -> {
            LearningExam e = new LearningExam();
            e.setUserId(userId);
            return e;
        });
        if (Boolean.TRUE.equals(exam.getPassed())) {
            throw new BusinessException("Ya aprobaste el examen");
        }
        if (stageRepository.findByUserId(userId).size() < TOTAL_STAGES) {
            throw new BusinessException("Completá las cinco etapas antes de rendir el examen");
        }

        int score = 0;
        List<Integer> wrong = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (ExamBank.QUESTIONS.get(i).correct().equals(answers.get(i))) {
                score++;
            } else {
                wrong.add(i + 1);
            }
        }

        boolean passed = score >= REQUIRED_SCORE;
        exam.setAttempts(exam.getAttempts() + 1);
        exam.setLastScore(score);
        if (passed) {
            exam.setPassed(true);
            exam.setPassedAt(LocalDateTime.now());
        } else {
            // Para volver a rendir hay que repasar: se reinician las cinco etapas.
            stageRepository.deleteByUserId(userId);
        }
        examRepository.save(exam);

        return new ExamResultResponse(score, total, REQUIRED_SCORE, passed, wrong);
    }
}
