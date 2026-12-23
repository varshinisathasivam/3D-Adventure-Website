package com.verdantia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ProfileDtos {
    private ProfileDtos() {}

    public record ProfileDto(Long userId, String username, String email, String bio, String selectedWorld, boolean avatarSaved) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(min = 2, max = 80) String username,
            @Size(max = 255) String bio,
            String selectedWorld
    ) {}
}
