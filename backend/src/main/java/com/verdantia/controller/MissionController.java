package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.*;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.MissionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
public class MissionController {

    private final MissionService missionService;
    private final AuthService authService;

    public MissionController(MissionService missionService, AuthService authService) {
        this.missionService = missionService;
        this.authService = authService;
    }

    @GetMapping
    public List<MissionDto> list(
            @RequestParam(required = false) String worldId,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String status,
            Authentication auth) {
        User user = (auth != null && auth.isAuthenticated()) ? authService.requireUserByEmail(auth.getName()) : null;
        return missionService.listMissions(worldId, difficulty, status, user);
    }

    @GetMapping("/{missionId}")
    public MissionDto get(@PathVariable String missionId, Authentication auth) {
        User user = (auth != null && auth.isAuthenticated()) ? authService.requireUserByEmail(auth.getName()) : null;
        return missionService.getMission(missionId, user);
    }

    @PostMapping("/{missionId}/submit")
    public MissionSubmitResponse submit(
            @PathVariable String missionId,
            @Valid @RequestBody MissionSubmitRequest req,
            Authentication auth) {
        User user = authService.requireUserByEmail(auth.getName());
        return missionService.submitMission(missionId, req, user);
    }
}
