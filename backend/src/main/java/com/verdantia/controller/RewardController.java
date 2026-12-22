package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.BadgeDto;
import com.verdantia.dto.ApiDtos.RewardDto;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.RewardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RewardController {

    private final RewardService rewardService;
    private final AuthService authService;

    public RewardController(RewardService rewardService, AuthService authService) {
        this.rewardService = rewardService;
        this.authService = authService;
    }

    @GetMapping("/rewards")
    public List<RewardDto> getRewards(Authentication auth) {
        User user = (auth != null && auth.isAuthenticated()) ? authService.requireUserByEmail(auth.getName()) : null;
        return rewardService.getRewardsForUser(user);
    }

    @GetMapping("/rewards/earned")
    public List<RewardDto> getEarnedRewards(Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return rewardService.getRewardsForUser(user).stream().filter(RewardDto::earned).toList();
    }

    @GetMapping("/badges")
    public List<BadgeDto> getBadges(Authentication auth) {
        User user = (auth != null && auth.isAuthenticated()) ? authService.requireUserByEmail(auth.getName()) : null;
        return rewardService.getBadgesForUser(user);
    }
}
