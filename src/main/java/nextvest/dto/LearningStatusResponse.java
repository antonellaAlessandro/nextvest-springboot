package nextvest.dto;

import java.util.List;

public record LearningStatusResponse(
        List<Integer> completedStages,
        int totalStages,
        boolean profileDone,
        boolean examAvailable,
        boolean examPassed,
        boolean enabled,
        int attempts,
        Integer lastScore,
        int requiredScore
) {}
