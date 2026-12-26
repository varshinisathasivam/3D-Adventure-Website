package com.verdantia.service;

import com.verdantia.dto.RewardDtos.BadgeDto;
import com.verdantia.dto.RewardDtos.RewardDto;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.util.LevelCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RewardService {

    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final RewardRepository rewardRepository;
    private final UserRewardRepository userRewardRepository;
    private final UserMissionRepository userMissionRepository;
    private final GameProgressRepository progressRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final ActivityLogRepository activityRepository;
    private final UserRepository userRepository;

    public RewardService(BadgeRepository badgeRepository,
                         UserBadgeRepository userBadgeRepository,
                         RewardRepository rewardRepository,
                         UserRewardRepository userRewardRepository,
                         UserMissionRepository userMissionRepository,
                         GameProgressRepository progressRepository,
                         LeaderboardRepository leaderboardRepository,
                         ActivityLogRepository activityRepository,
                         UserRepository userRepository) {
        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.rewardRepository = rewardRepository;
        this.userRewardRepository = userRewardRepository;
        this.userMissionRepository = userMissionRepository;
        this.progressRepository = progressRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
    }

    public List<BadgeDto> listBadges(String email) {
        User user = email == null ? null : userRepository.findByEmailIgnoreCase(email).orElse(null);
        Set<String> unlocked = user == null ? Set.of() :
                userBadgeRepository.findByUserId(user.getId()).stream()
                        .map(ub -> ub.getBadge().getId())
                        .collect(Collectors.toSet());
        return badgeRepository.findAll().stream()
                .map(b -> new BadgeDto(b.getId(), b.getTitle(), b.getDescription(), b.getIcon(),
                        b.getCategory(), b.getRequirementText(), b.getColor(), unlocked.contains(b.getId())))
                .toList();
    }

    public List<RewardDto> listRewards(String email, boolean earnedOnly) {
        User user = email == null ? null : userRepository.findByEmailIgnoreCase(email).orElse(null);
        Set<String> earned = user == null ? Set.of() :
                userRewardRepository.findByUserId(user.getId()).stream()
                        .map(ur -> ur.getReward().getId())
                        .collect(Collectors.toSet());
        return rewardRepository.findAll().stream()
                .filter(r -> !earnedOnly || earned.contains(r.getId()))
                .map(r -> new RewardDto(r.getId(), r.getTitle(), r.getDescription(), r.getXpBonus(),
                        r.getRequirementType(), r.getRequirementValue(), earned.contains(r.getId())))
                .toList();
    }

    public record EvaluationOutcome(List<String> newlyUnlockedBadges, List<String> newlyEarnedRewards) {}

    @Transactional
    public EvaluationOutcome evaluateAll(User user, GameProgress progress) {
        List<UserMission> completed = userMissionRepository.findByUserId(user.getId());
        int totalCompleted = completed.size();

        Map<String, Long> perWorld = completed.stream()
                .collect(Collectors.groupingBy(um -> um.getMission().getWorld().getId(), Collectors.counting()));

        int completedWorlds = (int) List.of("forest", "ocean", "desert", "future-city").stream()
                .filter(w -> perWorld.getOrDefault(w, 0L) >= 5)
                .count();
        if (progress.getCompletedWorldsCount() != completedWorlds) {
            progress.setCompletedWorldsCount(completedWorlds);
            progressRepository.save(progress);
        }

        List<String> newlyEarnedRewards = new ArrayList<>();
        int bonusXp = 0;

        for (Reward r : rewardRepository.findAll()) {
            if (userRewardRepository.existsByUserIdAndRewardId(user.getId(), r.getId())) continue;
            boolean qualified = switch (r.getRequirementType()) {
                case "missions" -> totalCompleted >= r.getRequirementValue();
                case "world_forest" -> perWorld.getOrDefault("forest", 0L) >= r.getRequirementValue();
                case "world_ocean" -> perWorld.getOrDefault("ocean", 0L) >= r.getRequirementValue();
                case "world_desert" -> perWorld.getOrDefault("desert", 0L) >= r.getRequirementValue();
                case "world_future-city" -> perWorld.getOrDefault("future-city", 0L) >= r.getRequirementValue();
                default -> false;
            };
            if (qualified) {
                userRewardRepository.save(new UserReward(user, r));
                newlyEarnedRewards.add(r.getId());
                bonusXp += r.getXpBonus();
                activityRepository.save(new ActivityLog(user, "reward", "Earned Reward: " + r.getTitle(),
                        r.getDescription(), r.getXpBonus()));
            }
        }

        if (bonusXp > 0) {
            int newXp = progress.getTotalXp() + bonusXp;
            int newLevel = LevelCalculator.calculateLevel(newXp);
            progress.setTotalXp(newXp);
            progress.setCurrentLevel(newLevel);
            progressRepository.save(progress);

            final int bonus = bonusXp;
            leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
                lb.setOverallXp(newXp);
                lb.setWeeklyXp(lb.getWeeklyXp() + bonus);
                lb.setLevel(newLevel);
                leaderboardRepository.save(lb);
            });
        }

        List<String> newlyUnlockedBadges = new ArrayList<>();
        unlockIfQualified(user, "first-step", totalCompleted >= 1, newlyUnlockedBadges);
        unlockIfQualified(user, "forest-guardian", perWorld.getOrDefault("forest", 0L) >= 5, newlyUnlockedBadges);
        unlockIfQualified(user, "ocean-protector", perWorld.getOrDefault("ocean", 0L) >= 5, newlyUnlockedBadges);
        unlockIfQualified(user, "desert-weaver", perWorld.getOrDefault("desert", 0L) >= 5, newlyUnlockedBadges);
        unlockIfQualified(user, "city-architect", perWorld.getOrDefault("future-city", 0L) >= 5, newlyUnlockedBadges);
        unlockIfQualified(user, "xp-500", progress.getTotalXp() >= 500, newlyUnlockedBadges);
        unlockIfQualified(user, "planet-restorer", totalCompleted >= 20, newlyUnlockedBadges);

        return new EvaluationOutcome(newlyUnlockedBadges, newlyEarnedRewards);
    }

    @Transactional
    public List<String> evaluateRewardsAndBadges(User user, GameProgress progress) {
        return evaluateAll(user, progress).newlyEarnedRewards();
    }

    private void unlockIfQualified(User user, String badgeId, boolean condition, List<String> newlyUnlocked) {
        if (!condition || userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), badgeId)) {
            return;
        }
        badgeRepository.findById(badgeId).ifPresent(b -> {
            userBadgeRepository.save(new UserBadge(user, b));
            newlyUnlocked.add(badgeId);
            activityRepository.save(new ActivityLog(user, "badge", "Unlocked: " + b.getTitle(), b.getDescription(), null));
        });
    }
}
