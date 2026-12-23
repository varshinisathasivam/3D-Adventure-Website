package com.verdantia.service;

import com.verdantia.dto.DashboardDtos.ActivityDto;
import com.verdantia.dto.DashboardDtos.DashboardSummaryDto;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.util.LevelCalculator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final GameProgressRepository progressRepository;
    private final MissionRepository missionRepository;
    private final UserMissionRepository userMissionRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserRewardRepository userRewardRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final ActivityLogRepository activityRepository;

    public DashboardService(UserRepository userRepository,
                            UserProfileRepository profileRepository,
                            GameProgressRepository progressRepository,
                            MissionRepository missionRepository,
                            UserMissionRepository userMissionRepository,
                            UserBadgeRepository userBadgeRepository,
                            UserRewardRepository userRewardRepository,
                            LeaderboardRepository leaderboardRepository,
                            ActivityLogRepository activityRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.progressRepository = progressRepository;
        this.missionRepository = missionRepository;
        this.userMissionRepository = userMissionRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.userRewardRepository = userRewardRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.activityRepository = activityRepository;
    }

    public DashboardSummaryDto getDashboard(String email) {
        User user = requireUser(email);
        UserProfile profile = profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
        GameProgress progress = progressRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Progress not found."));

        List<String> completedMissionIds = userMissionRepository.findByUserId(user.getId()).stream()
                .map(um -> um.getMission().getId())
                .toList();
        List<String> unlockedBadgeIds = userBadgeRepository.findByUserId(user.getId()).stream()
                .map(ub -> ub.getBadge().getId())
                .toList();
        List<String> earnedRewardIds = userRewardRepository.findByUserId(user.getId()).stream()
                .map(ur -> ur.getReward().getId())
                .toList();
        List<ActivityDto> activities = activityRepository.findTop20ByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(a -> new ActivityDto(a.getId(), a.getType(), a.getTitle(), a.getDetail(), a.getXpEarned(), a.getCreatedAt()))
                .toList();

        int totalMissions = (int) missionRepository.count();
        int completedCount = completedMissionIds.size();
        int overallPercent = totalMissions == 0 ? 0 : Math.round((completedCount * 100f) / totalMissions);

        return new DashboardSummaryDto(
                user.getId(),
                profile.getUsername(),
                user.getEmail(),
                profile.isAvatarSaved(),
                progress.getTotalXp(),
                progress.getCurrentLevel(),
                LevelCalculator.progressPercent(progress.getTotalXp()),
                completedCount,
                totalMissions,
                overallPercent,
                completedMissionIds,
                unlockedBadgeIds,
                earnedRewardIds,
                activities,
                profile.getSelectedWorld()
        );
    }

    @Transactional
    public DashboardSummaryDto resetProgress(String email) {
        User user = requireUser(email);
        userMissionRepository.deleteByUserId(user.getId());
        userBadgeRepository.deleteByUserId(user.getId());
        userRewardRepository.deleteByUserId(user.getId());
        activityRepository.deleteByUserId(user.getId());

        GameProgress progress = progressRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Progress not found."));
        progress.setTotalXp(0);
        progress.setCurrentLevel(1);
        progress.setCompletedMissionsCount(0);
        progress.setCompletedWorldsCount(0);
        progressRepository.save(progress);

        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
            lb.setOverallXp(0);
            lb.setWeeklyXp(0);
            lb.setLevel(1);
            lb.setMissionsCompleted(0);
            leaderboardRepository.save(lb);
        });

        activityRepository.save(new ActivityLog(user, "world", "Progress Reset",
                "Player progress reset to fresh start.", null));

        return getDashboard(email);
    }

    private User requireUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }
}
