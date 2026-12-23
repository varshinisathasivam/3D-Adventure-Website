package com.verdantia.service;

import com.verdantia.dto.AvatarSettingsDtos.AvatarDto;
import com.verdantia.dto.AvatarSettingsDtos.SettingsDto;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class AvatarSettingsService {

    private static final Set<String> VALID_QUALITY = Set.of("low", "medium", "high");

    private final UserRepository userRepository;
    private final AvatarRepository avatarRepository;
    private final UserProfileRepository profileRepository;
    private final UserSettingsRepository settingsRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final ActivityLogRepository activityRepository;

    public AvatarSettingsService(UserRepository userRepository,
                                 AvatarRepository avatarRepository,
                                 UserProfileRepository profileRepository,
                                 UserSettingsRepository settingsRepository,
                                 LeaderboardRepository leaderboardRepository,
                                 BadgeRepository badgeRepository,
                                 UserBadgeRepository userBadgeRepository,
                                 ActivityLogRepository activityRepository) {
        this.userRepository = userRepository;
        this.avatarRepository = avatarRepository;
        this.profileRepository = profileRepository;
        this.settingsRepository = settingsRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.activityRepository = activityRepository;
    }

    public AvatarDto getAvatar(String email) {
        User user = requireUser(email);
        Avatar avatar = avatarRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avatar not found."));
        return toAvatarDto(avatar);
    }

    @Transactional
    public AvatarDto updateAvatar(String email, AvatarDto dto) {
        User user = requireUser(email);
        Avatar avatar = avatarRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avatar not found."));

        if (dto.characterType() != null && !dto.characterType().isBlank()) avatar.setCharacterType(dto.characterType().trim());
        if (dto.outfitColor() != null && !dto.outfitColor().isBlank()) avatar.setOutfitColor(dto.outfitColor().trim());
        if (dto.hairColor() != null && !dto.hairColor().isBlank()) avatar.setHairColor(dto.hairColor().trim());
        if (dto.skinTone() != null && !dto.skinTone().isBlank()) avatar.setSkinTone(dto.skinTone().trim());
        if (dto.hairstyle() != null && !dto.hairstyle().isBlank()) avatar.setHairstyle(dto.hairstyle().trim());
        if (dto.accessory() != null && !dto.accessory().isBlank()) avatar.setAccessory(dto.accessory().trim());
        avatarRepository.save(avatar);

        profileRepository.findByUserId(user.getId()).ifPresent(profile -> {
            profile.setAvatarSaved(true);
            profileRepository.save(profile);
        });

        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
            lb.setAvatarColor(avatar.getOutfitColor());
            lb.setCharacterType(avatar.getCharacterType());
            leaderboardRepository.save(lb);
        });

        if (!userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), "avatar-crafter")) {
            badgeRepository.findById("avatar-crafter").ifPresent(badge -> {
                userBadgeRepository.save(new UserBadge(user, badge));
                activityRepository.save(new ActivityLog(user, "badge", "Unlocked: " + badge.getTitle(),
                        badge.getDescription(), null));
            });
        }

        return toAvatarDto(avatar);
    }

    public SettingsDto getSettings(String email) {
        User user = requireUser(email);
        UserSettings settings = settingsRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Settings not found."));
        return toSettingsDto(settings);
    }

    @Transactional
    public SettingsDto updateSettings(String email, SettingsDto dto) {
        User user = requireUser(email);
        UserSettings settings = settingsRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Settings not found."));

        String quality = dto.graphicsQuality() != null ? dto.graphicsQuality().trim().toLowerCase() : "medium";
        if (!VALID_QUALITY.contains(quality)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid graphicsQuality: " + quality);
        }

        settings.setSoundEnabled(dto.soundEnabled());
        settings.setGraphicsQuality(quality);
        settings.setReducedMotion(dto.reducedMotion());
        settingsRepository.save(settings);
        return toSettingsDto(settings);
    }

    private User requireUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private AvatarDto toAvatarDto(Avatar a) {
        return new AvatarDto(a.getCharacterType(), a.getOutfitColor(), a.getHairColor(),
                a.getSkinTone(), a.getHairstyle(), a.getAccessory());
    }

    private SettingsDto toSettingsDto(UserSettings s) {
        return new SettingsDto(s.isSoundEnabled(), s.getGraphicsQuality(), s.isReducedMotion());
    }
}
