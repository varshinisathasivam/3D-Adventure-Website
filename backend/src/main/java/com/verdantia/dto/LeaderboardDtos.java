package com.verdantia.dto;

public final class LeaderboardDtos {
    private LeaderboardDtos() {}

    public record LeaderboardEntryDto(
            int rank,
            Long userId,
            String username,
            String avatarColor,
            String characterType,
            int level,
            int weeklyXp,
            int overallXp,
            int missionsCompleted,
            boolean isCurrentUser
    ) {}
}
