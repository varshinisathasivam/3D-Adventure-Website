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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WorldControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private WorldRepository worldRepository;
    @Autowired private MissionRepository missionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private GameProgressRepository progressRepository;
    @Autowired private UserMissionRepository userMissionRepository;
    @Autowired private JwtService jwtService;

    @Test
    void listsWorldsWithUnlockLevelAndRestorationProgress() throws Exception {
        World forest = worldRepository.save(new World("forest", "Green Forest", "Canopy", "Desc", "#10b981", "#34d399", 1, "Trees"));
        World desert = worldRepository.save(new World("desert", "Desert World", "Oasis", "Desc", "#f59e0b", "#facc15", 2, "Water"));
        Mission m1 = missionRepository.save(new Mission("forest-1", forest, 1, "Plant", "Short", "Inst", "Easy", 80, 20, "Clearing", 0, 0, 0));
        missionRepository.save(new Mission("forest-2", forest, 2, "Protect", "Short", "Inst", "Easy", 85, 20, "Hollow", 1, 0, 1));

        User user = new User();
        user.setEmail("world@verdantia.test");
        user.setPasswordHash("hashed");
        user = userRepository.save(user);

        GameProgress progress = new GameProgress();
        progress.setUser(user);
        progress.setCurrentLevel(1);
        progressRepository.save(progress);

        userMissionRepository.save(new UserMission(user, m1, 1, 1, 80));

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());

        mockMvc.perform(get("/api/worlds/forest")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unlocked").value(true))
                .andExpect(jsonPath("$.restorationPercent").value(50))
                .andExpect(jsonPath("$.completedMissions").value(1));

        mockMvc.perform(get("/api/worlds/desert")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unlocked").value(false));

        mockMvc.perform(get("/api/worlds/unknown-world"))
                .andExpect(status().isNotFound());
    }
}
