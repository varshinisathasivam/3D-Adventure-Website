package com.verdantia.controller;

import com.verdantia.dto.DashboardDtos.DashboardSummaryDto;
import com.verdantia.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/dashboard", "/progress"})
    public DashboardSummaryDto getDashboard(Authentication auth) {
        return dashboardService.getDashboard(auth.getName());
    }

    @PostMapping("/progress/reset")
    public DashboardSummaryDto resetProgress(Authentication auth) {
        return dashboardService.resetProgress(auth.getName());
    }
}
