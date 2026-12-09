package nextvest.dto;

import java.util.List;

public record ExamResultResponse(
        int score,
        int total,
        int requiredScore,
        boolean passed,
        List<Integer> wrongQuestions
) {}
