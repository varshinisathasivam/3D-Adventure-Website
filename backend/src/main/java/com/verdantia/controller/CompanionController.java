package com.verdantia.controller;

import com.verdantia.dto.CompanionDtos.CompanionMessageDto;
import com.verdantia.dto.CompanionDtos.SaveCompanionMessageRequest;
import com.verdantia.service.CompanionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companion")
public class CompanionController {

    private final CompanionService companionService;

    public CompanionController(CompanionService companionService) {
        this.companionService = companionService;
    }

    @GetMapping("/history")
    public List<CompanionMessageDto> getHistory(Authentication auth) {
        return companionService.getHistory(auth.getName());
    }

    @PostMapping("/history")
    public CompanionMessageDto saveMessage(Authentication auth, @Valid @RequestBody SaveCompanionMessageRequest req) {
        return companionService.saveMessage(auth.getName(), req);
    }

    @DeleteMapping("/history")
    public Map<String, String> clearHistory(Authentication auth) {
        companionService.clearHistory(auth.getName());
        return Map.of("message", "Companion chat history cleared.");
    }
}
