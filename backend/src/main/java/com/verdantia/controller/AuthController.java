package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.*;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final ProfileService profileService;

    public AuthController(AuthService authService, ProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "verdantia-backend");
    }

    @PostMapping("/auth/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/auth/logout")
    public Map<String, String> logout() {
        // Stateless JWT logout: client discards token.
        return Map.of("message", "Logged out successfully.");
    }

    @GetMapping("/auth/me")
    public AuthUserDto me(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        ProfileDto p = profileService.getProfile(user);
        return new AuthUserDto(user.getId(), p.username(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
