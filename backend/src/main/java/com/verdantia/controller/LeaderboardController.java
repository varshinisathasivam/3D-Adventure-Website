package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.LeaderboardEntryDto;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.LeaderboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;
    private final AuthService authService;

    public LeaderboardController(LeaderboardService leaderboardService, AuthService authService) {
        this.leaderboardService = leaderboardService;
        this.authService = authService;
    }

    @GetMapping
    public List<LeaderboardEntryDto> getLeaderboard(
            @RequestParam(defaultValue = "overall") String period,
            Authentication auth) {
        User user = (auth != null && auth.isAuthenticated()) ? authService.requireUserByEmail(auth.getName()) : null;
        return leaderboardService.getLeaderboard(period, user);
    }
}
