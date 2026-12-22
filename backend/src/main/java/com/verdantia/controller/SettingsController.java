package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.SettingsDto;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.ProfileService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final AuthService authService;
    private final ProfileService profileService;

    public SettingsController(AuthService authService, ProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    @GetMapping
    public SettingsDto getSettings(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return profileService.getSettings(user);
    }

    @PutMapping
    public SettingsDto updateSettings(@RequestBody SettingsDto req, Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return profileService.updateSettings(user, req);
    }
}
