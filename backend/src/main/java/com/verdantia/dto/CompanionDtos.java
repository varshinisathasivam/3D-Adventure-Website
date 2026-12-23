package com.verdantia.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class CompanionDtos {
    private CompanionDtos() {}

    public record CompanionMessageDto(Long id, String sender, String text, String actionTip, Instant createdAt) {}

    public record SaveCompanionMessageRequest(
            @NotBlank String sender,
            @NotBlank String text,
            String actionTip
    ) {}
}
