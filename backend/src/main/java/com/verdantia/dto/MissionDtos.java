package com.verdantia.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;

public final class MissionDtos {
    private MissionDtos() {}

    public record MissionQuestionDto(String id, String prompt, List<String> options, String explanation) {}

    public record MissionDto(
            String id,
            String worldId,
            int order,
            String title,
            String shortDescription,
            String instructions,
            String difficulty,
            int xpReward,
            int ecoImpactPoints,
            String locationLabel,
            double[] coordinates,
            boolean completed,
            List<MissionQuestionDto> questions
    ) {}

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
}
