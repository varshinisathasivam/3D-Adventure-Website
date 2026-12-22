package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.CompanionMessageDto;
import com.verdantia.dto.ApiDtos.SaveCompanionMessageRequest;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.CompanionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companion/history")
public class CompanionController {

    private final CompanionService companionService;
    private final AuthService authService;

    public CompanionController(CompanionService companionService, AuthService authService) {
        this.companionService = companionService;
        this.authService = authService;
    }

    @GetMapping
    public List<CompanionMessageDto> getHistory(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return companionService.getHistory(user);
    }

    @PostMapping
    public CompanionMessageDto saveMessage(@Valid @RequestBody SaveCompanionMessageRequest req, Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return companionService.saveMessage(user, req);
    }

    @DeleteMapping
    public Map<String, String> clearHistory(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        companionService.clearHistory(user);
        return Map.of("message", "Companion chat history cleared.");
    }
}
