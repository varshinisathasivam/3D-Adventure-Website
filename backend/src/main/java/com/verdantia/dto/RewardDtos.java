package com.verdantia.dto;

public final class RewardDtos {
    private RewardDtos() {}

    public record BadgeDto(String id, String title, String description, String icon, String category, String requirementText, String color, boolean unlocked) {}

    public record RewardDto(String id, String title, String description, int xpBonus, String requirementType, int requirementValue, boolean earned) {}
}
