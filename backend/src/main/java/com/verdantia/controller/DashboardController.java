package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.DashboardDto;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuthService authService;

    public DashboardController(DashboardService dashboardService, AuthService authService) {
        this.dashboardService = dashboardService;
        this.authService = authService;
    }

    @GetMapping({"/dashboard", "/progress"})
    public DashboardDto getDashboard(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return dashboardService.getDashboard(user);
    }

    @PostMapping("/progress/reset")
    public Map<String, String> resetProgress(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        dashboardService.resetProgress(user);
        return Map.of("message", "Progress reset successfully.");
    }
}
