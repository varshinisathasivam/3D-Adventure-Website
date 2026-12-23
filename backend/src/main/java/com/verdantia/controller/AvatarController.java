package com.verdantia.controller;

import com.verdantia.dto.AvatarSettingsDtos.AvatarDto;
import com.verdantia.service.AvatarSettingsService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/avatar")
public class AvatarController {

    private final AvatarSettingsService avatarSettingsService;

    public AvatarController(AvatarSettingsService avatarSettingsService) {
        this.avatarSettingsService = avatarSettingsService;
    }

    @GetMapping
    public AvatarDto getAvatar(Authentication auth) {
        return avatarSettingsService.getAvatar(auth.getName());
    }

    @PutMapping
    public AvatarDto updateAvatar(Authentication auth, @RequestBody AvatarDto dto) {
        return avatarSettingsService.updateAvatar(auth.getName(), dto);
    }
}
