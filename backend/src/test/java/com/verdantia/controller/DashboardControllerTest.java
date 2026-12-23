package com.verdantia.controller;

import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DashboardControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private UserProfileRepository profileRepository;
    @Autowired private GameProgressRepository progressRepository;
    @Autowired private LeaderboardRepository leaderboardRepository;
    @Autowired private WorldRepository worldRepository;
    @Autowired private MissionRepository missionRepository;
    @Autowired private UserMissionRepository userMissionRepository;
    @Autowired private JwtService jwtService;

    @Test
    void returnsDashboardSummaryAndResetsPlayerProgress() throws Exception {
        User user = new User();
        user.setEmail("dash@verdantia.test");
        user.setPasswordHash("hashed");
        user = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setUsername("DashHero");
        profileRepository.save(profile);

        GameProgress progress = new GameProgress();
        progress.setUser(user);
        progress.setTotalXp(160);
        progress.setCurrentLevel(2);
        progress.setCompletedMissionsCount(1);
        progressRepository.save(progress);

        LeaderboardEntry lb = new LeaderboardEntry();
        lb.setUser(user);
        lb.setUsername("DashHero");
        lb.setOverallXp(160);
        leaderboardRepository.save(lb);

        World forest = worldRepository.save(new World("forest", "Green Forest", "Canopy", "Desc", "#10b981", "#34d399", 1, "Trees"));
        Mission m1 = missionRepository.save(new Mission("forest-1", forest, 1, "Plant", "Short", "Inst", "Easy", 80, 20, "Clearing", 0, 0, 0));
        userMissionRepository.save(new UserMission(user, m1, 1, 1, 80));

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());

        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("DashHero"))
                .andExpect(jsonPath("$.xp").value(160))
                .andExpect(jsonPath("$.level").value(2))
                .andExpect(jsonPath("$.completedMissionsCount").value(1));

        mockMvc.perform(post("/api/progress/reset")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.xp").value(0))
                .andExpect(jsonPath("$.level").value(1))
                .andExpect(jsonPath("$.completedMissionsCount").value(0));
    }
}
