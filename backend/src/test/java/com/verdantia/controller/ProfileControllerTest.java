package com.verdantia.controller;

import com.verdantia.entity.LeaderboardEntry;
import com.verdantia.entity.User;
import com.verdantia.entity.UserProfile;
import com.verdantia.repository.LeaderboardRepository;
import com.verdantia.repository.UserProfileRepository;
import com.verdantia.repository.UserRepository;
import com.verdantia.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProfileControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private UserProfileRepository profileRepository;
    @Autowired private LeaderboardRepository leaderboardRepository;
    @Autowired private JwtService jwtService;

    @Test
    void getsAndUpdatesProfileAndSyncsLeaderboardUsername() throws Exception {
        User user = new User();
        user.setEmail("profile@verdantia.test");
        user.setPasswordHash("hashed");
        user = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setUsername("OldName");
        profileRepository.save(profile);

        LeaderboardEntry lb = new LeaderboardEntry();
        lb.setUser(user);
        lb.setUsername("OldName");
        leaderboardRepository.save(lb);

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());

        mockMvc.perform(get("/api/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("OldName"));

        mockMvc.perform(put("/api/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ForestGuardian","bio":"Saving trees","selectedWorld":"ocean"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("ForestGuardian"))
                .andExpect(jsonPath("$.selectedWorld").value("ocean"));

        assertEquals("ForestGuardian", leaderboardRepository.findByUserId(user.getId()).orElseThrow().getUsername());
    }
}
