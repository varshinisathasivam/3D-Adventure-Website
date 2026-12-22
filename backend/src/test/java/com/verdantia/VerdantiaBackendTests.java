package com.verdantia;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.verdantia.dto.ApiDtos.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VerdantiaBackendTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullAuthMissionProfileAndLeaderboardFlow() throws Exception {
        // 1. Register user
        RegisterRequest reg = new RegisterRequest("EcoTester", "ecotester@verdantia.local", "secret123");
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.username").value("EcoTester"))
                .andReturn();

        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        // 2. Prevent duplicate email
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isConflict());

        // 3. Reject unauthorized access to protected endpoint
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());

        // 4. Submit forest-1 mission with correct answers
        MissionSubmitRequest submit = new MissionSubmitRequest(Map.of("f1-q1", 0, "f1-q2", 1));
        mockMvc.perform(post("/api/missions/forest-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submit)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.alreadyCompleted").value(false))
                .andExpect(jsonPath("$.xpAwarded").value(80))
                .andExpect(jsonPath("$.newlyUnlockedBadges[0]").value("first-step"));

        // 5. Duplicate submission must NOT award XP again
        mockMvc.perform(post("/api/missions/forest-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submit)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alreadyCompleted").value(true))
                .andExpect(jsonPath("$.xpAwarded").value(0));

        // 6. Avatar update
        AvatarDto avatar = new AvatarDto("spirit", "#8b5cf6", "#1e293b", "#f1c27d", "flowing", "halo");
        mockMvc.perform(put("/api/avatar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(avatar)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.characterType").value("spirit"));

        // 7. Leaderboard reflects user XP (80 mission XP + 25 rew-starter bonus XP)
        mockMvc.perform(get("/api/leaderboard?period=overall")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("EcoTester"))
                .andExpect(jsonPath("$[0].overallXp").value(105));
    }
}
