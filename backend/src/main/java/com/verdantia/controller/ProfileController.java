package com.verdantia.controller;

import com.verdantia.dto.ProfileDtos.ProfileDto;
import com.verdantia.dto.ProfileDtos.UpdateProfileRequest;
import com.verdantia.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileDto getProfile(Authentication auth) {
        return profileService.getProfile(auth.getName());
    }

    @PutMapping
    public ProfileDto updateProfile(Authentication auth, @Valid @RequestBody UpdateProfileRequest req) {
        return profileService.updateProfile(auth.getName(), req);
    }
}
