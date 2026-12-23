package com.verdantia.dto;

public final class AvatarSettingsDtos {
    private AvatarSettingsDtos() {}

    public record AvatarDto(
            String characterType,
            String outfitColor,
            String hairColor,
            String skinTone,
            String hairstyle,
            String accessory
    ) {}

    public record SettingsDto(
            boolean soundEnabled,
            String graphicsQuality,
            boolean reducedMotion
    ) {}
}
