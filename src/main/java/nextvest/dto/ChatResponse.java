package nextvest.dto;

public record ChatResponse(
        String reply,
        int remainingToday,
        int dailyLimit
) {}
