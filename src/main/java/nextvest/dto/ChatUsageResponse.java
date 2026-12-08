package nextvest.dto;

public record ChatUsageResponse(
        int usedToday,
        int remainingToday,
        int dailyLimit
) {}
