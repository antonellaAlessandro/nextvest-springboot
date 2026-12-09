package nextvest.controller;

import jakarta.validation.Valid;
import nextvest.dto.ExamQuestionResponse;
import nextvest.dto.ExamResultResponse;
import nextvest.dto.ExamSubmitRequest;
import nextvest.dto.LearningStatusResponse;
import nextvest.security.AccessGuard;
import nextvest.service.LearningService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/learning")
public class LearningController {

    private final LearningService learningService;
    private final AccessGuard accessGuard;

    public LearningController(LearningService learningService, AccessGuard accessGuard) {
        this.learningService = learningService;
        this.accessGuard = accessGuard;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<LearningStatusResponse> getStatus(@PathVariable Integer userId,
                                                            Authentication authentication) {
        accessGuard.checkOwnerOrAdmin(userId, authentication);
        return ResponseEntity.ok(learningService.getStatus(userId));
    }

    @PostMapping("/user/{userId}/stages/{stage}/complete")
    public ResponseEntity<LearningStatusResponse> completeStage(@PathVariable Integer userId,
                                                                @PathVariable int stage,
                                                                Authentication authentication) {
        accessGuard.checkOwnerOrAdmin(userId, authentication);
        return ResponseEntity.ok(learningService.completeStage(userId, stage));
    }

    @GetMapping("/exam/questions")
    public ResponseEntity<List<ExamQuestionResponse>> getQuestions() {
        return ResponseEntity.ok(learningService.getExamQuestions());
    }

    @PostMapping("/user/{userId}/exam")
    public ResponseEntity<ExamResultResponse> submitExam(@PathVariable Integer userId,
                                                         @Valid @RequestBody ExamSubmitRequest request,
                                                         Authentication authentication) {
        accessGuard.checkOwnerOrAdmin(userId, authentication);
        return ResponseEntity.ok(learningService.submitExam(userId, request.answers()));
    }
}
