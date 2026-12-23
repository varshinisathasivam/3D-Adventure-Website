package com.verdantia.controller;

import com.verdantia.dto.AvatarSettingsDtos.SettingsDto;
import com.verdantia.service.AvatarSettingsService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final AvatarSettingsService avatarSettingsService;

    public SettingsController(AvatarSettingsService avatarSettingsService) {
        this.avatarSettingsService = avatarSettingsService;
    }

    @GetMapping
    public SettingsDto getSettings(Authentication auth) {
        return avatarSettingsService.getSettings(auth.getName());
    }

    @PutMapping
    public SettingsDto updateSettings(Authentication auth, @RequestBody SettingsDto dto) {
        return avatarSettingsService.updateSettings(auth.getName(), dto);
    }
}
