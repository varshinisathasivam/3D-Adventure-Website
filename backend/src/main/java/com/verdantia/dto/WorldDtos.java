package com.verdantia.dto;

public final class WorldDtos {
    private WorldDtos() {}

    public record WorldDto(
            String id,
            String name,
            String subtitle,
            String description,
            String themeColor,
            String accentColor,
            int unlockLevel,
            String environmentFocus,
            int restorationPercent,
            int completedMissions,
            int totalMissions,
            boolean unlocked
    ) {}
}
