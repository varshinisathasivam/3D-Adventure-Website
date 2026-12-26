package com.verdantia.controller;

import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
class MissionControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private WorldRepository worldRepository;
    @Autowired private MissionRepository missionRepository;
    @Autowired private MissionQuestionRepository questionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private GameProgressRepository progressRepository;
    @Autowired private JwtService jwtService;

    @Test
    void gradesMissionOnceEnforcesWorldLockAndRejectsBadOptionIndex() throws Exception {
        World forest = worldRepository.save(new World("forest", "Green Forest", "Canopy", "Desc", "#10b981", "#34d399", 1, "Trees"));
        World city = worldRepository.save(new World("future-city", "Future City", "Solaris", "Desc", "#8b5cf6", "#38bdf8", 3, "Energy"));

        Mission m1 = missionRepository.save(new Mission("forest-1", forest, 1, "Plant Trees", "Short", "Inst", "Easy", 80, 20, "Clearing", 0, 0, 0));
        questionRepository.save(new MissionQuestion("f1-q1", m1, 1, "Why native trees?", "[\"Biodiversity\",\"Plastic\"]", 0, "Biodiversity"));

        Mission c1 = missionRepository.save(new Mission("city-1", city, 1, "Solar Grid", "Short", "Inst", "Easy", 90, 20, "Plaza", 0, 0, 0));
        questionRepository.save(new MissionQuestion("c1-q1", c1, 1, "Why batteries?", "[\"Store solar\",\"Coal\"]", 0, "Storage"));

        User user = new User();
        user.setEmail("mission@verdantia.test");
        user.setPasswordHash("hashed");
        user = userRepository.save(user);

        GameProgress progress = new GameProgress();
        progress.setUser(user);
        progress.setCurrentLevel(1);
        progressRepository.save(progress);

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());

        mockMvc.perform(get("/api/missions?worldId=forest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("forest-1"))
                .andExpect(jsonPath("$[0].questions[0].correctIndex").doesNotExist());

        // Locked world returns 403
        mockMvc.perform(post("/api/missions/city-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answers\":{\"c1-q1\":0}}"))
                .andExpect(status().isForbidden());

        // Out-of-bounds option returns 400
        mockMvc.perform(post("/api/missions/forest-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answers\":{\"f1-q1\":99}}"))
                .andExpect(status().isBadRequest());

        // First valid pass awards 80 mission XP + 25 starter reward bonus = 105 XP
        mockMvc.perform(post("/api/missions/forest-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answers\":{\"f1-q1\":0,\"f1-q2\":1}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.alreadyCompleted").value(false))
                .andExpect(jsonPath("$.xpAwarded").value(80))
                .andExpect(jsonPath("$.totalXp").value(105))
                .andExpect(jsonPath("$.newlyUnlockedBadges[0]").value("first-step"))
                .andExpect(jsonPath("$.newlyEarnedRewards[0]").value("rew-starter"));

        // Repeat submission awards 0 XP
        mockMvc.perform(post("/api/missions/forest-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answers\":{\"f1-q1\":0,\"f1-q2\":1}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alreadyCompleted").value(true))
                .andExpect(jsonPath("$.xpAwarded").value(0));
    }
}
