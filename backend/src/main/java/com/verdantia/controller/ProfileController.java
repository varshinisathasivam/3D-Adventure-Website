package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.ProfileDto;
import com.verdantia.dto.ApiDtos.UpdateProfileRequest;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final AuthService authService;
    private final ProfileService profileService;

    public ProfileController(AuthService authService, ProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileDto getProfile(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return profileService.getProfile(user);
    }

    @PutMapping
    public ProfileDto updateProfile(@Valid @RequestBody UpdateProfileRequest req, Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return profileService.updateProfile(user, req);
    }
}
