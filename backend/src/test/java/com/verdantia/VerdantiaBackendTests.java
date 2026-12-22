package com.verdantia;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.verdantia.dto.ApiDtos.*;
import com.verdantia.entity.GameProgress;
import com.verdantia.repository.GameProgressRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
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

    @Autowired
    private GameProgressRepository progressRepository;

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
                .andExpect(jsonPath("$[?(@.username == 'EcoTester')].overallXp").value(105))
                .andExpect(jsonPath("$[?(@.username == 'EcoTester')].isCurrentUser").value(true));
    }

    @Test
    void lockedWorldAndInvalidAnswerOptionAreRejected() throws Exception {
        RegisterRequest reg = new RegisterRequest("LockTester", "locktester@verdantia.local", "secret123");
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        // Locked world: Future City requires Level 3, user is Level 1 -> 403 Forbidden
        MissionSubmitRequest citySubmit = new MissionSubmitRequest(Map.of("c1-q1", 0));
        mockMvc.perform(post("/api/missions/city-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(citySubmit)))
                .andExpect(status().isForbidden());

        // Out-of-bounds answer index -> 400 Bad Request
        MissionSubmitRequest badIndex = new MissionSubmitRequest(Map.of("f1-q1", 99, "f1-q2", 1));
        mockMvc.perform(post("/api/missions/forest-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badIndex)))
                .andExpect(status().isBadRequest());

        // Negative answer index -> 400 Bad Request
        MissionSubmitRequest negativeIndex = new MissionSubmitRequest(Map.of("f1-q1", -1, "f1-q2", 1));
        mockMvc.perform(post("/api/missions/forest-1/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(negativeIndex)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rewardBonusXpUnlocksXp500BadgeImmediately() throws Exception {
        RegisterRequest reg = new RegisterRequest("BadgeOrderTester", "badgeorder@verdantia.local", "secret123");
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andReturn();
        var regJson = objectMapper.readTree(regRes.getResponse().getContentAsString());
        String token = regJson.get("token").asText();
        long userId = regJson.get("user").get("id").asLong();

        // Complete forest-1..4 normally (80 + 85 + 95 + 100 + 25 rew-starter = 385 XP).
        submitOk(token, "forest-1", Map.of("f1-q1", 0, "f1-q2", 1));
        submitOk(token, "forest-2", Map.of("f2-q1", 0, "f2-q2", 1));
        submitOk(token, "forest-3", Map.of("f3-q1", 1, "f3-q2", 0));
        submitOk(token, "forest-4", Map.of("f4-q1", 0, "f4-q2", 0));

        // Position XP at 360 so forest-5 mission XP alone (+120) reaches 480 (< 500),
        // while rew-forest bonus XP (+50) pushes totalXp to 530 (>= 500).
        // If badges were evaluated before rewards, xp-500 would NOT unlock on this request.
        int forest5MissionXp = 120;
        int forestRewardBonusXp = 50;
        GameProgress progress = progressRepository.findByUserId(userId).orElseThrow();
        progress.setTotalXp(360);
        progressRepository.save(progress);

        assertTrue(progress.getTotalXp() + forest5MissionXp < 500,
                "Mission XP alone must stay below 500 XP");
        assertTrue(progress.getTotalXp() + forest5MissionXp + forestRewardBonusXp >= 500,
                "Mission XP + reward bonus XP must reach 500 XP or above");

        mockMvc.perform(post("/api/missions/forest-5/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MissionSubmitRequest(Map.of("f5-q1", 1, "f5-q2", 0)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.xpAwarded").value(forest5MissionXp))
                .andExpect(jsonPath("$.totalXp").value(530))
                .andExpect(jsonPath("$.newlyEarnedRewards[0]").value("rew-forest"))
                .andExpect(jsonPath("$.newlyUnlockedBadges[?(@ == 'xp-500')]").isNotEmpty())
                .andExpect(jsonPath("$.newlyUnlockedBadges[?(@ == 'forest-guardian')]").isNotEmpty());
    }

    @Test
    void globalExceptionHandlerReturns400ForMalformedJsonAnd404ForMissingEndpoint() throws Exception {
        // Malformed JSON on public login endpoint -> 400 with consistent response shape
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{malformed-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed JSON request body."));

        // Authenticated request to unknown route -> 404 via NoResourceFoundException
        RegisterRequest reg = new RegisterRequest("NotFoundTester", "notfound@verdantia.local", "secret123");
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/does-not-exist")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Resource not found."));
    }

    private void submitOk(String token, String missionId, Map<String, Integer> answers) throws Exception {
        mockMvc.perform(post("/api/missions/" + missionId + "/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MissionSubmitRequest(answers))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true));
    }
}
