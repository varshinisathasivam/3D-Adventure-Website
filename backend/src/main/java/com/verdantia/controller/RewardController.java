package com.verdantia.controller;

import com.verdantia.dto.RewardDtos.BadgeDto;
import com.verdantia.dto.RewardDtos.RewardDto;
import com.verdantia.service.RewardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/badges")
    public List<BadgeDto> listBadges(Authentication auth) {
        return rewardService.listBadges(auth == null ? null : auth.getName());
    }

    @GetMapping("/rewards")
    public List<RewardDto> listRewards(Authentication auth) {
        return rewardService.listRewards(auth == null ? null : auth.getName(), false);
    }

    @GetMapping("/rewards/earned")
    public List<RewardDto> listEarnedRewards(Authentication auth) {
        return rewardService.listRewards(auth.getName(), true);
    }
}
