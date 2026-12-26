package com.verdantia.controller;

import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.security.JwtService;
import com.verdantia.service.RewardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RewardControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private RewardService rewardService;
    @Autowired private UserRepository userRepository;
    @Autowired private GameProgressRepository progressRepository;
    @Autowired private WorldRepository worldRepository;
    @Autowired private MissionRepository missionRepository;
    @Autowired private UserMissionRepository userMissionRepository;
    @Autowired private RewardRepository rewardRepository;
    @Autowired private BadgeRepository badgeRepository;
    @Autowired private UserBadgeRepository userBadgeRepository;
    @Autowired private JwtService jwtService;

    @Test
    void awardsMilestoneBonusXpBeforeXp500BadgeCheckAndExposesEndpoints() throws Exception {
        User user = new User();
        user.setEmail("rewards@verdantia.test");
        user.setPasswordHash("hashed");
        user = userRepository.save(user);

        GameProgress progress = new GameProgress();
        progress.setUser(user);
        progress.setTotalXp(480); // below 500 before reward bonus
        progressRepository.save(progress);

        World forest = worldRepository.save(new World("forest", "Green Forest", "Canopy", "Desc", "#10b981", "#34d399", 1, "Trees"));
        Mission m1 = missionRepository.save(new Mission("forest-1", forest, 1, "Plant", "Short", "Inst", "Easy", 80, 20, "Clearing", 0, 0, 0));
        userMissionRepository.save(new UserMission(user, m1, 1, 1, 80));

        rewardRepository.save(new Reward("rew-starter", "Seedling Kit", "1 mission", 25, "missions", 1));
        badgeRepository.save(new Badge("xp-500", "Planetary Catalyst", "500 XP", "Sparkles", "milestone", "500 XP", "#facc15"));

        List<String> earned = rewardService.evaluateRewardsAndBadges(user, progress);
        assertEquals(List.of("rew-starter"), earned);
        assertEquals(505, progress.getTotalXp());
        assertTrue(userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), "xp-500"));

        // Re-running does not award duplicate bonus XP
        assertTrue(rewardService.evaluateRewardsAndBadges(user, progress).isEmpty());
        assertEquals(505, progress.getTotalXp());

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());

        mockMvc.perform(get("/api/rewards/earned").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("rew-starter"))
                .andExpect(jsonPath("$[0].earned").value(true));

        mockMvc.perform(get("/api/badges").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='xp-500')].unlocked").value(true));
    }
}
