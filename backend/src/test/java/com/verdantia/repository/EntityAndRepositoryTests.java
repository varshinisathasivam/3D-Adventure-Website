package com.verdantia.repository;

import com.verdantia.entity.*;
import com.verdantia.util.LevelCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class EntityAndRepositoryTests {

    @Autowired private UserRepository userRepository;
    @Autowired private UserProfileRepository profileRepository;
    @Autowired private AvatarRepository avatarRepository;
    @Autowired private UserSettingsRepository settingsRepository;
    @Autowired private GameProgressRepository progressRepository;
    @Autowired private WorldRepository worldRepository;
    @Autowired private MissionRepository missionRepository;
    @Autowired private MissionQuestionRepository questionRepository;
    @Autowired private UserMissionRepository userMissionRepository;
    @Autowired private BadgeRepository badgeRepository;
    @Autowired private UserBadgeRepository userBadgeRepository;
    @Autowired private RewardRepository rewardRepository;
    @Autowired private UserRewardRepository userRewardRepository;
    @Autowired private LeaderboardRepository leaderboardRepository;
    @Autowired private ActivityLogRepository activityLogRepository;
    @Autowired private CompanionMessageRepository companionMessageRepository;

    private User newUser(String email, String hash) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(hash);
        return user;
    }

    private LeaderboardEntry newLeaderboardEntry(User user, String username, String color, String characterType) {
        LeaderboardEntry entry = new LeaderboardEntry();
        entry.setUser(user);
        entry.setUsername(username);
        entry.setAvatarColor(color);
        entry.setCharacterType(characterType);
        return entry;
    }

    @Test
    void persistsUserCoreProfileAvatarSettingsAndEnforcesUniqueEmail() {
        User user = userRepository.saveAndFlush(newUser("explorer@verdantia.test", "$2a$10$hash"));
        assertNotNull(user.getId());
        assertTrue(userRepository.existsByEmailIgnoreCase("EXPLORER@verdantia.test"));

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setUsername("EcoRanger");
        profileRepository.saveAndFlush(profile);
        assertNotNull(profile.getCreatedAt());

        Avatar avatar = new Avatar();
        avatar.setUser(user);
        avatarRepository.saveAndFlush(avatar);

        UserSettings settings = new UserSettings();
        settings.setUser(user);
        settingsRepository.saveAndFlush(settings);

        GameProgress progress = new GameProgress();
        progress.setUser(user);
        progress.setTotalXp(160);
        progress.setCurrentLevel(LevelCalculator.calculateLevel(160));
        progressRepository.saveAndFlush(progress);

        assertEquals("EcoRanger", profileRepository.findByUserId(user.getId()).orElseThrow().getUsername());
        assertEquals("ranger", avatarRepository.findByUserId(user.getId()).orElseThrow().getCharacterType());
        assertEquals("medium", settingsRepository.findByUserId(user.getId()).orElseThrow().getGraphicsQuality());
        assertEquals(2, progressRepository.findByUserId(user.getId()).orElseThrow().getCurrentLevel());

        assertThrows(DataIntegrityViolationException.class, () ->
                userRepository.saveAndFlush(newUser("explorer@verdantia.test", "$2a$10$other"))
        );
    }

    @Test
    void persistsWorldMissionsQuestionsAndEnforcesDuplicateMissionConstraint() {
        User user = userRepository.saveAndFlush(newUser("ranger@verdantia.test", "$2a$10$hash"));

        World forest = worldRepository.saveAndFlush(new World(
                "forest", "Green Forest", "Canopy", "Restore forest", "#10b981", "#34d399", 1, "Reforestation"
        ));
        Mission m1 = missionRepository.saveAndFlush(new Mission(
                "forest-1", forest, 1, "Plant Trees", "Short", "Instructions", "Easy", 80, 20, "Clearing", 0, 0, 0
        ));
        missionRepository.saveAndFlush(new Mission(
                "forest-2", forest, 2, "Protect Wildlife", "Short", "Instructions", "Easy", 85, 20, "Hollow", 1, 0, 1
        ));
        questionRepository.saveAndFlush(new MissionQuestion(
                "f1-q1", m1, 1, "Why plant native trees?", "[\"A\",\"B\"]", 0, "Biodiversity"
        ));

        List<Mission> orderedMissions = missionRepository.findByWorldIdOrderByOrderAsc("forest");
        assertEquals(List.of("forest-1", "forest-2"), orderedMissions.stream().map(Mission::getId).toList());
        assertEquals(1, questionRepository.findByMissionIdOrderByQuestionOrderAsc("forest-1").size());

        userMissionRepository.saveAndFlush(new UserMission(user, m1, 1, 1, 80));
        assertTrue(userMissionRepository.existsByUserIdAndMissionId(user.getId(), "forest-1"));
        assertThrows(DataIntegrityViolationException.class, () ->
                userMissionRepository.saveAndFlush(new UserMission(user, m1, 1, 1, 80))
        );
    }

    @Test
    void enforcesDuplicateBadgeAndRewardConstraints() {
        User user = userRepository.saveAndFlush(newUser("badges@verdantia.test", "$2a$10$hash"));

        Badge badge = badgeRepository.saveAndFlush(new Badge(
                "first-step", "First Sprout", "Complete 1 mission", "Sprout", "milestone", "1 mission", "#10b981"
        ));
        userBadgeRepository.saveAndFlush(new UserBadge(user, badge));
        assertTrue(userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), "first-step"));
        assertThrows(DataIntegrityViolationException.class, () ->
                userBadgeRepository.saveAndFlush(new UserBadge(user, badge))
        );
    }

    @Test
    void enforcesDuplicateRewardConstraint() {
        User user = userRepository.saveAndFlush(newUser("rewards@verdantia.test", "$2a$10$hash"));

        Reward reward = rewardRepository.saveAndFlush(new Reward(
                "rew-starter", "Seedling Kit", "First mission", 25, "missions", 1
        ));
        userRewardRepository.saveAndFlush(new UserReward(user, reward));
        assertTrue(userRewardRepository.existsByUserIdAndRewardId(user.getId(), "rew-starter"));
        assertThrows(DataIntegrityViolationException.class, () ->
                userRewardRepository.saveAndFlush(new UserReward(user, reward))
        );
    }

    @Test
    void ordersLeaderboardAndUserActivityAndCompanionHistory() {
        User u1 = userRepository.saveAndFlush(newUser("u1@verdantia.test", "$2a$10$hash"));
        User u2 = userRepository.saveAndFlush(newUser("u2@verdantia.test", "$2a$10$hash"));

        LeaderboardEntry e1 = newLeaderboardEntry(u1, "Alpha", "#10b981", "ranger");
        e1.setOverallXp(120);
        e1.setWeeklyXp(120);

        LeaderboardEntry e2 = newLeaderboardEntry(u2, "Beta", "#38bdf8", "botanist");
        e2.setOverallXp(350);
        e2.setWeeklyXp(90);

        leaderboardRepository.saveAndFlush(e1);
        leaderboardRepository.saveAndFlush(e2);

        assertEquals("Beta", leaderboardRepository.findAllByOrderByOverallXpDesc().get(0).getUsername());
        assertEquals("Alpha", leaderboardRepository.findAllByOrderByWeeklyXpDesc().get(0).getUsername());

        activityLogRepository.saveAndFlush(new ActivityLog(u1, "mission", "Planted Trees", "Forest", 80));
        assertEquals(1, activityLogRepository.findTop20ByUserIdOrderByCreatedAtDesc(u1.getId()).size());

        companionMessageRepository.saveAndFlush(new CompanionMessage(u1, "user", "How to save water?", null));
        companionMessageRepository.saveAndFlush(new CompanionMessage(u1, "assistant", "Use drip irrigation.", "Save water"));
        assertEquals(2, companionMessageRepository.findByUserIdOrderByCreatedAtAsc(u1.getId()).size());
    }
}
