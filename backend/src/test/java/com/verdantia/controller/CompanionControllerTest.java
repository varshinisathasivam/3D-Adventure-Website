package com.verdantia.controller;

import com.verdantia.entity.User;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CompanionControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtService jwtService;

    @Test
    void persistsAndClearsUserScopedCompanionHistory() throws Exception {
        User u1 = new User();
        u1.setEmail("comp1@verdantia.test");
        u1.setPasswordHash("hashed");
        u1 = userRepository.save(u1);

        User u2 = new User();
        u2.setEmail("comp2@verdantia.test");
        u2.setPasswordHash("hashed");
        u2 = userRepository.save(u2);

        String t1 = jwtService.generateToken(u1.getId(), u1.getEmail(), u1.getRole());
        String t2 = jwtService.generateToken(u2.getId(), u2.getEmail(), u2.getRole());

        mockMvc.perform(post("/api/companion/history")
                        .header("Authorization", "Bearer " + t1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sender":"user","text":"How do riparian buffers help?","actionTip":null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sender").value("user"));

        // Second user does not see first user's chat history
        mockMvc.perform(get("/api/companion/history")
                        .header("Authorization", "Bearer " + t2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get("/api/companion/history")
                        .header("Authorization", "Bearer " + t1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("How do riparian buffers help?"));

        mockMvc.perform(delete("/api/companion/history")
                        .header("Authorization", "Bearer " + t1))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/companion/history")
                        .header("Authorization", "Bearer " + t1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
