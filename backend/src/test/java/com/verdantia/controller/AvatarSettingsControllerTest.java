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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AvatarSettingsControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private UserProfileRepository profileRepository;
    @Autowired private AvatarRepository avatarRepository;
    @Autowired private UserSettingsRepository settingsRepository;
    @Autowired private BadgeRepository badgeRepository;
    @Autowired private UserBadgeRepository userBadgeRepository;
    @Autowired private JwtService jwtService;

    @Test
    void updatesAvatarUnlocksBadgeAndUpdatesSettings() throws Exception {
        User user = new User();
        user.setEmail("avatar@verdantia.test");
        user.setPasswordHash("hashed");
        user = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setUsername("Creator");
        profileRepository.save(profile);

        Avatar avatar = new Avatar();
        avatar.setUser(user);
        avatarRepository.save(avatar);

        UserSettings settings = new UserSettings();
        settings.setUser(user);
        settingsRepository.save(settings);

        badgeRepository.save(new Badge("avatar-crafter", "Identity Forged", "Save custom avatar", "UserCheck", "milestone", "Save avatar", "#38bdf8"));

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());

        mockMvc.perform(put("/api/avatar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"characterType":"botanist","outfitColor":"#22c55e","hairColor":"#0f172a","skinTone":"#f1c27d","hairstyle":"long","accessory":"sun-hat"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.characterType").value("botanist"))
                .andExpect(jsonPath("$.outfitColor").value("#22c55e"));

        assertTrue(profileRepository.findByUserId(user.getId()).orElseThrow().isAvatarSaved());
        assertTrue(userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), "avatar-crafter"));

        mockMvc.perform(put("/api/settings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"soundEnabled":false,"graphicsQuality":"low","reducedMotion":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soundEnabled").value(false))
                .andExpect(jsonPath("$.graphicsQuality").value("low"))
                .andExpect(jsonPath("$.reducedMotion").value(true));

        mockMvc.perform(get("/api/settings")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.graphicsQuality").value("low"));
    }
}
