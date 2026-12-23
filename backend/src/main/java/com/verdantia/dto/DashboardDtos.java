package com.verdantia.dto;

import java.time.Instant;
import java.util.List;

public final class DashboardDtos {
    private DashboardDtos() {}

    public record ActivityDto(Long id, String type, String title, String detail, Integer xpEarned, Instant timestamp) {}

    public record DashboardSummaryDto(
            Long userId,
            String username,
            String email,
            boolean avatarSaved,
            int xp,
            int level,
            int progressPercent,
            int completedMissionsCount,
            int totalMissionsCount,
            int overallRestorationPercent,
            List<String> completedMissionIds,
            List<String> unlockedBadgeIds,
            List<String> earnedRewardIds,
            List<ActivityDto> recentActivities,
            String selectedWorld
    ) {}
}
