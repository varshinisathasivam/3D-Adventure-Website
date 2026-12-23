package com.verdantia.config;

import com.verdantia.entity.User;
import com.verdantia.repository.UserRepository;
import com.verdantia.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(SecurityConfigTest.ProbeConfig.class)
class SecurityConfigTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtService jwtService;
    @Autowired private PasswordEncoder passwordEncoder;

    private User savedUser;

    @BeforeEach
    void setupUser() {
        userRepository.deleteAll();
        User user = new User();
        user.setEmail("security-user@verdantia.test");
        user.setPasswordHash(passwordEncoder.encode("StrongPass123!"));
        user.setRole("USER");
        savedUser = userRepository.save(user);
    }

    @Test
    void publicEndpointsAreAccessibleWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        mockMvc.perform(get("/api/worlds/__probe"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointRejectsMissingAndInvalidBearerTokensWith401Json() throws Exception {
        mockMvc.perform(get("/api/dashboard/__probe"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/dashboard/__probe")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void protectedEndpointAllowsValidJwtAndEnforcesRoleForAdminRoutes() throws Exception {
        String token = jwtService.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getRole());

        mockMvc.perform(get("/api/dashboard/__probe")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        mockMvc.perform(get("/api/admin/audit")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        assertTrue(passwordEncoder.matches("StrongPass123!", savedUser.getPasswordHash()));
    }

    @TestConfiguration
    static class ProbeConfig {
        @Bean
        ProbeController probeController() {
            return new ProbeController();
        }
    }

    @RestController
    static class ProbeController {
        @GetMapping("/api/health")
        Map<String, String> health() {
            return Map.of("status", "ok");
        }

        @GetMapping("/api/worlds/__probe")
        Map<String, String> worlds() {
            return Map.of("worlds", "open");
        }

        @GetMapping("/api/dashboard/__probe")
        Map<String, Boolean> dashboard() {
            return Map.of("ok", true);
        }

        @GetMapping("/api/admin/audit")
        Map<String, Boolean> admin() {
            return Map.of("admin", true);
        }
    }
}
