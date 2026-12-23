package com.verdantia.controller;

import com.verdantia.dto.LeaderboardDtos.LeaderboardEntryDto;
import com.verdantia.service.LeaderboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    public List<LeaderboardEntryDto> getLeaderboard(
            @RequestParam(defaultValue = "overall") String period,
            Authentication auth) {
        return leaderboardService.getLeaderboard(period, auth == null ? null : auth.getName());
    }
}
