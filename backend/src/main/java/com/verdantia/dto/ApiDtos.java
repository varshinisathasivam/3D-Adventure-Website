package com.verdantia.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class ApiDtos {
    private ApiDtos() {}

    // ---- Auth ----
    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 80) String username,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 100) String password
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record AuthUserDto(Long id, String username, String email, String role, Instant joinedAt) {}

    public record AuthResponse(String token, AuthUserDto user) {}

    // ---- Profile, Avatar, Settings ----
    public record ProfileDto(Long userId, String username, String email, String bio, String selectedWorld, boolean avatarSaved) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(min = 2, max = 80) String username,
            @Size(max = 255) String bio,
            String selectedWorld
    ) {}

    public record AvatarDto(String characterType, String outfitColor, String hairColor, String skinTone, String hairstyle, String accessory) {}

    public record SettingsDto(boolean soundEnabled, String graphicsQuality, boolean reducedMotion) {}

    // ---- Worlds ----
    public record WorldDto(String id, String name, String subtitle, String description, String themeColor, String accentColor, int unlockLevel, String environmentFocus, int restorationPercent, int completedMissions, int totalMissions, boolean unlocked) {}

    // ---- Missions ----
    public record MissionQuestionDto(String id, String prompt, List<String> options, String explanation) {}

    public record MissionDto(String id, String worldId, int order, String title, String shortDescription, String instructions, String difficulty, int xpReward, int ecoImpactPoints, String locationLabel, double[] coordinates, boolean completed, List<MissionQuestionDto> questions) {}

    public record MissionSubmitRequest(@NotEmpty Map<String, Integer> answers) {}

    public record QuestionResultDto(String questionId, boolean correct, int correctIndex, String explanation) {}

    public record MissionSubmitResponse(
            boolean passed,
            boolean alreadyCompleted,
            int score,
            int totalQuestions,
            int xpAwarded,
            int totalXp,
            int level,
            boolean leveledUp,
            List<String> newlyUnlockedBadges,
            List<String> newlyEarnedRewards,
            List<QuestionResultDto> questionResults
    ) {}

    // ---- Rewards & Badges ----
    public record BadgeDto(String id, String title, String description, String icon, String category, String requirementText, String color, boolean unlocked) {}

    public record RewardDto(String id, String title, String description, int xpBonus, String requirementType, int requirementValue, boolean earned) {}

    // ---- Leaderboard ----
    public record LeaderboardEntryDto(int rank, Long userId, String username, String avatarColor, String characterType, int level, int weeklyXp, int overallXp, int missionsCompleted, boolean isCurrentUser) {}

    // ---- Dashboard & Activity ----
    public record ActivityDto(Long id, String type, String title, String detail, Integer xpEarned, Instant timestamp) {}

    public record DashboardDto(
            AuthUserDto user,
            AvatarDto avatar,
            boolean avatarSaved,
            SettingsDto settings,
            int xp,
            int level,
            int progressPercent,
            int completedMissionsCount,
            int totalMissionsCount,
            int overallRestorationPercent,
            List<String> completedMissionIds,
            List<String> unlockedBadgeIds,
            List<String> earnedRewardIds,
            List<WorldDto> worlds,
            List<ActivityDto> recentActivities,
            String selectedWorld
    ) {}

    // ---- Companion ----
    public record CompanionMessageDto(Long id, String sender, String text, String actionTip, Instant createdAt) {}

    public record SaveCompanionMessageRequest(
            @NotBlank String sender,
            @NotBlank String text,
            String actionTip
    ) {}
}
