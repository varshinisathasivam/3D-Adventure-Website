package com.verdantia.service;

import com.verdantia.dto.ApiDtos.*;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserProfileRepository profileRepository;
    private final AvatarRepository avatarRepository;
    private final UserSettingsRepository settingsRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final ActivityLogRepository activityRepository;
    private final RewardService rewardService;

    public ProfileService(UserProfileRepository profileRepository,
                          AvatarRepository avatarRepository,
                          UserSettingsRepository settingsRepository,
                          LeaderboardRepository leaderboardRepository,
                          ActivityLogRepository activityRepository,
                          RewardService rewardService) {
        this.profileRepository = profileRepository;
        this.avatarRepository = avatarRepository;
        this.settingsRepository = settingsRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.activityRepository = activityRepository;
        this.rewardService = rewardService;
    }

    public ProfileDto getProfile(User user) {
        UserProfile p = profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            UserProfile np = new UserProfile();
            np.setUser(user);
            np.setUsername(user.getEmail().split("@")[0]);
            return profileRepository.save(np);
        });
        return new ProfileDto(user.getId(), p.getUsername(), user.getEmail(), p.getBio(), p.getSelectedWorld(), p.isAvatarSaved());
    }

    @Transactional
    public ProfileDto updateProfile(User user, UpdateProfileRequest req) {
        UserProfile p = profileRepository.findByUserId(user.getId()).orElseThrow();
        p.setUsername(req.username().trim());
        if (req.bio() != null) p.setBio(req.bio().trim());
        if (req.selectedWorld() != null && !req.selectedWorld().isBlank()) p.setSelectedWorld(req.selectedWorld());
        profileRepository.save(p);

        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
            lb.setUsername(p.getUsername());
            leaderboardRepository.save(lb);
        });
        return new ProfileDto(user.getId(), p.getUsername(), user.getEmail(), p.getBio(), p.getSelectedWorld(), p.isAvatarSaved());
    }

    public AvatarDto getAvatar(User user) {
        Avatar a = avatarRepository.findByUserId(user.getId()).orElseGet(() -> {
            Avatar na = new Avatar();
            na.setUser(user);
            return avatarRepository.save(na);
        });
        return new AvatarDto(a.getCharacterType(), a.getOutfitColor(), a.getHairColor(), a.getSkinTone(), a.getHairstyle(), a.getAccessory());
    }

    @Transactional
    public AvatarDto updateAvatar(User user, AvatarDto req) {
        Avatar a = avatarRepository.findByUserId(user.getId()).orElseGet(() -> {
            Avatar na = new Avatar();
            na.setUser(user);
            return na;
        });
        if (req.characterType() != null) a.setCharacterType(req.characterType());
        if (req.outfitColor() != null) a.setOutfitColor(req.outfitColor());
        if (req.hairColor() != null) a.setHairColor(req.hairColor());
        if (req.skinTone() != null) a.setSkinTone(req.skinTone());
        if (req.hairstyle() != null) a.setHairstyle(req.hairstyle());
        if (req.accessory() != null) a.setAccessory(req.accessory());
        avatarRepository.save(a);

        UserProfile p = profileRepository.findByUserId(user.getId()).orElseThrow();
        p.setAvatarSaved(true);
        profileRepository.save(p);

        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
            lb.setAvatarColor(a.getOutfitColor());
            lb.setCharacterType(a.getCharacterType());
            leaderboardRepository.save(lb);
        });

        activityRepository.save(new ActivityLog(user, "avatar", "Avatar Customized",
                "Saved " + a.getCharacterType() + " explorer look.", null));
        rewardService.evaluateAndGrantBadges(user);

        return new AvatarDto(a.getCharacterType(), a.getOutfitColor(), a.getHairColor(), a.getSkinTone(), a.getHairstyle(), a.getAccessory());
    }

    public SettingsDto getSettings(User user) {
        UserSettings s = settingsRepository.findByUserId(user.getId()).orElseGet(() -> {
            UserSettings ns = new UserSettings();
            ns.setUser(user);
            return settingsRepository.save(ns);
        });
        return new SettingsDto(s.isSoundEnabled(), s.getGraphicsQuality(), s.isReducedMotion());
    }

    @Transactional
    public SettingsDto updateSettings(User user, SettingsDto req) {
        UserSettings s = settingsRepository.findByUserId(user.getId()).orElseGet(() -> {
            UserSettings ns = new UserSettings();
            ns.setUser(user);
            return ns;
        });
        s.setSoundEnabled(req.soundEnabled());
        s.setGraphicsQuality("low".equalsIgnoreCase(req.graphicsQuality()) ? "low" : "medium");
        s.setReducedMotion(req.reducedMotion());
        settingsRepository.save(s);
        return new SettingsDto(s.isSoundEnabled(), s.getGraphicsQuality(), s.isReducedMotion());
    }
}
