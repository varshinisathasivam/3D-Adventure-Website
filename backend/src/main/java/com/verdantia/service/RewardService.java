package com.verdantia.service;

import com.verdantia.dto.ApiDtos.BadgeDto;
import com.verdantia.dto.ApiDtos.RewardDto;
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
    private final UserProfileRepository profileRepository;
    private final ActivityLogRepository activityRepository;
    private final LeaderboardRepository leaderboardRepository;

    public RewardService(BadgeRepository badgeRepository,
                         UserBadgeRepository userBadgeRepository,
                         RewardRepository rewardRepository,
                         UserRewardRepository userRewardRepository,
                         UserMissionRepository userMissionRepository,
                         GameProgressRepository progressRepository,
                         UserProfileRepository profileRepository,
                         ActivityLogRepository activityRepository,
                         LeaderboardRepository leaderboardRepository) {
        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.rewardRepository = rewardRepository;
        this.userRewardRepository = userRewardRepository;
        this.userMissionRepository = userMissionRepository;
        this.progressRepository = progressRepository;
        this.profileRepository = profileRepository;
        this.activityRepository = activityRepository;
        this.leaderboardRepository = leaderboardRepository;
    }

    public List<BadgeDto> getBadgesForUser(User user) {
        Set<String> unlocked = user == null ? Set.of() : userBadgeRepository.findByUserId(user.getId())
                .stream().map(ub -> ub.getBadge().getId()).collect(Collectors.toSet());
        return badgeRepository.findAll().stream()
                .map(b -> new BadgeDto(b.getId(), b.getTitle(), b.getDescription(), b.getIcon(),
                        b.getCategory(), b.getRequirementText(), b.getColor(), unlocked.contains(b.getId())))
                .toList();
    }

    public List<RewardDto> getRewardsForUser(User user) {
        Set<String> earned = user == null ? Set.of() : userRewardRepository.findByUserId(user.getId())
                .stream().map(ur -> ur.getReward().getId()).collect(Collectors.toSet());
        return rewardRepository.findAll().stream()
                .map(r -> new RewardDto(r.getId(), r.getTitle(), r.getDescription(), r.getXpBonus(),
                        r.getRequirementType(), r.getRequirementValue(), earned.contains(r.getId())))
                .toList();
    }

    @Transactional
    public List<String> evaluateAndGrantBadges(User user) {
        List<UserMission> completed = userMissionRepository.findByUserId(user.getId());
        int totalDone = completed.size();
        Map<String, Long> byWorld = completed.stream()
                .collect(Collectors.groupingBy(um -> um.getMission().getWorld().getId(), Collectors.counting()));
        int totalXp = progressRepository.findByUserId(user.getId()).map(GameProgress::getTotalXp).orElse(0);
        boolean avatarSaved = profileRepository.findByUserId(user.getId()).map(UserProfile::isAvatarSaved).orElse(false);

        List<String> eligible = new ArrayList<>();
        if (totalDone >= 1) eligible.add("first-step");
        if (avatarSaved) eligible.add("avatar-crafter");
        if (totalXp >= 500) eligible.add("xp-500");
        if (totalDone >= 20) eligible.add("planet-restorer");
        if (byWorld.getOrDefault("forest", 0L) >= 5) eligible.add("forest-guardian");
        if (byWorld.getOrDefault("ocean", 0L) >= 5) eligible.add("ocean-protector");
        if (byWorld.getOrDefault("desert", 0L) >= 5) eligible.add("desert-weaver");
        if (byWorld.getOrDefault("future-city", 0L) >= 5) eligible.add("city-architect");

        List<String> newlyUnlocked = new ArrayList<>();
        for (String badgeId : eligible) {
            if (!userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), badgeId)) {
                badgeRepository.findById(badgeId).ifPresent(badge -> {
                    userBadgeRepository.save(new UserBadge(user, badge));
                    activityRepository.save(new ActivityLog(user, "badge",
                            "Unlocked: " + badge.getTitle(), badge.getDescription(), null));
                    newlyUnlocked.add(badgeId);
                });
            }
        }
        return newlyUnlocked;
    }

    @Transactional
    public List<String> evaluateAndGrantRewards(User user) {
        List<UserMission> completed = userMissionRepository.findByUserId(user.getId());
        int totalDone = completed.size();
        Map<String, Long> byWorld = completed.stream()
                .collect(Collectors.groupingBy(um -> um.getMission().getWorld().getId(), Collectors.counting()));

        List<String> newlyEarned = new ArrayList<>();
        for (Reward r : rewardRepository.findAll()) {
            if (userRewardRepository.existsByUserIdAndRewardId(user.getId(), r.getId())) continue;
            boolean ok = switch (r.getRequirementType()) {
                case "missions" -> totalDone >= r.getRequirementValue();
                case "world_forest" -> byWorld.getOrDefault("forest", 0L) >= r.getRequirementValue();
                case "world_ocean" -> byWorld.getOrDefault("ocean", 0L) >= r.getRequirementValue();
                case "world_desert" -> byWorld.getOrDefault("desert", 0L) >= r.getRequirementValue();
                case "world_future-city" -> byWorld.getOrDefault("future-city", 0L) >= r.getRequirementValue();
                default -> false;
            };
            if (ok) {
                userRewardRepository.save(new UserReward(user, r));
                newlyEarned.add(r.getId());
                if (r.getXpBonus() > 0) {
                    progressRepository.findByUserId(user.getId()).ifPresent(gp -> {
                        int updatedXp = gp.getTotalXp() + r.getXpBonus();
                        int updatedLevel = LevelCalculator.calculateLevel(updatedXp);
                        gp.setTotalXp(updatedXp);
                        gp.setCurrentLevel(updatedLevel);
                        progressRepository.save(gp);
                        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
                            lb.setOverallXp(updatedXp);
                            lb.setWeeklyXp(lb.getWeeklyXp() + r.getXpBonus());
                            lb.setLevel(updatedLevel);
                            leaderboardRepository.save(lb);
                        });
                    });
                    activityRepository.save(new ActivityLog(user, "badge",
                            "Reward Earned: " + r.getTitle(),
                            r.getDescription() + " • +" + r.getXpBonus() + " XP bonus", r.getXpBonus()));
                }
            }
        }
        return newlyEarned;
    }
}
