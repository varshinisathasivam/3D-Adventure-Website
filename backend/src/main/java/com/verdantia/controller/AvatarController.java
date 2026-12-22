package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.AvatarDto;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.ProfileService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/avatar")
public class AvatarController {

    private final AuthService authService;
    private final ProfileService profileService;

    public AvatarController(AuthService authService, ProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    @GetMapping
    public AvatarDto getAvatar(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return profileService.getAvatar(user);
    }

    @PutMapping
    public AvatarDto updateAvatar(@RequestBody AvatarDto req, Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return profileService.updateAvatar(user, req);
    }
}
