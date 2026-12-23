package com.verdantia.controller;

import com.verdantia.entity.LeaderboardEntry;
import com.verdantia.entity.User;
import com.verdantia.repository.LeaderboardRepository;
import com.verdantia.repository.UserRepository;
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
class LeaderboardControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private LeaderboardRepository leaderboardRepository;
    @Autowired private JwtService jwtService;

    @Test
    void sortsWeeklyAndOverallLeaderboardAndHighlightsCurrentUser() throws Exception {
        User u1 = new User();
        u1.setEmail("alpha@verdantia.test");
        u1.setPasswordHash("hashed");
        u1 = userRepository.save(u1);

        User u2 = new User();
        u2.setEmail("beta@verdantia.test");
        u2.setPasswordHash("hashed");
        u2 = userRepository.save(u2);

        LeaderboardEntry e1 = new LeaderboardEntry();
        e1.setUser(u1);
        e1.setUsername("Alpha");
        e1.setOverallXp(200);
        e1.setWeeklyXp(400);
        leaderboardRepository.save(e1);

        LeaderboardEntry e2 = new LeaderboardEntry();
        e2.setUser(u2);
        e2.setUsername("Beta");
        e2.setOverallXp(500);
        e2.setWeeklyXp(100);
        leaderboardRepository.save(e2);

        String token = jwtService.generateToken(u1.getId(), u1.getEmail(), u1.getRole());

        mockMvc.perform(get("/api/leaderboard?period=overall")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("Beta"))
                .andExpect(jsonPath("$[0].rank").value(1))
                .andExpect(jsonPath("$[1].username").value("Alpha"))
                .andExpect(jsonPath("$[1].isCurrentUser").value(true));

        mockMvc.perform(get("/api/leaderboard?period=weekly")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("Alpha"))
                .andExpect(jsonPath("$[0].isCurrentUser").value(true));
    }
}
