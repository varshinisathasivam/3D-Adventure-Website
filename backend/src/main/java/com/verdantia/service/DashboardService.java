package com.verdantia.service;

import com.verdantia.dto.ApiDtos.*;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.util.LevelCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final ProfileService profileService;
    private final WorldService worldService;
    private final GameProgressRepository progressRepository;
    private final UserMissionRepository userMissionRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserRewardRepository userRewardRepository;
    private final MissionRepository missionRepository;
    private final ActivityLogRepository activityRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final UserProfileRepository profileRepository;

    public DashboardService(ProfileService profileService,
                            WorldService worldService,
                            GameProgressRepository progressRepository,
                            UserMissionRepository userMissionRepository,
                            UserBadgeRepository userBadgeRepository,
                            UserRewardRepository userRewardRepository,
                            MissionRepository missionRepository,
                            ActivityLogRepository activityRepository,
                            LeaderboardRepository leaderboardRepository,
                            UserProfileRepository profileRepository) {
        this.profileService = profileService;
        this.worldService = worldService;
        this.progressRepository = progressRepository;
        this.userMissionRepository = userMissionRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.userRewardRepository = userRewardRepository;
        this.missionRepository = missionRepository;
        this.activityRepository = activityRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.profileRepository = profileRepository;
    }

    public DashboardDto getDashboard(User user) {
        ProfileDto profile = profileService.getProfile(user);
        AvatarDto avatar = profileService.getAvatar(user);
        SettingsDto settings = profileService.getSettings(user);
        GameProgress gp = progressRepository.findByUserId(user.getId()).orElseGet(() -> {
            GameProgress n = new GameProgress();
            n.setUser(user);
            return progressRepository.save(n);
        });

        List<String> doneMissionIds = userMissionRepository.findByUserId(user.getId())
                .stream().map(um -> um.getMission().getId()).toList();
        List<String> badgeIds = userBadgeRepository.findByUserId(user.getId())
                .stream().map(ub -> ub.getBadge().getId()).toList();
        List<String> rewardIds = userRewardRepository.findByUserId(user.getId())
                .stream().map(ur -> ur.getReward().getId()).toList();

        int totalMissions = (int) missionRepository.count();
        int overallPct = totalMissions == 0 ? 0 : Math.round((doneMissionIds.size() * 100f) / totalMissions);

        List<ActivityDto> activities = activityRepository.findTop20ByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(a -> new ActivityDto(a.getId(), a.getType(), a.getTitle(), a.getDetail(), a.getXpEarned(), a.getCreatedAt()))
                .toList();

        return new DashboardDto(
                new AuthUserDto(user.getId(), profile.username(), user.getEmail(), user.getRole(), user.getCreatedAt()),
                avatar, profile.avatarSaved(), settings,
                gp.getTotalXp(), gp.getCurrentLevel(), LevelCalculator.progressPercent(gp.getTotalXp()),
                doneMissionIds.size(), totalMissions, overallPct,
                doneMissionIds, badgeIds, rewardIds,
                worldService.getWorlds(user), activities, profile.selectedWorld()
        );
    }

    @Transactional
    public void resetProgress(User user) {
        userMissionRepository.deleteByUserId(user.getId());
        userRewardRepository.deleteByUserId(user.getId());
        userBadgeRepository.deleteByUserId(user.getId());
        activityRepository.deleteByUserId(user.getId());

        progressRepository.findByUserId(user.getId()).ifPresent(gp -> {
            gp.setTotalXp(0);
            gp.setCurrentLevel(1);
            gp.setCompletedMissionsCount(0);
            gp.setCompletedWorldsCount(0);
            progressRepository.save(gp);
        });

        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
            lb.setWeeklyXp(0);
            lb.setOverallXp(0);
            lb.setLevel(1);
            lb.setMissionsCompleted(0);
            leaderboardRepository.save(lb);
        });

        profileRepository.findByUserId(user.getId()).ifPresent(p -> {
            p.setAvatarSaved(false);
            profileRepository.save(p);
        });

        activityRepository.save(new ActivityLog(user, "world", "Progress Reset",
                "Fresh planetary adventure started.", null));
    }
}
