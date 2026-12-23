package com.verdantia.controller;

import com.verdantia.dto.MissionDtos.*;
import com.verdantia.service.MissionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
public class MissionController {

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping
    public List<MissionDto> listMissions(Authentication auth,
                                         @RequestParam(required = false) String worldId,
                                         @RequestParam(required = false) String difficulty,
                                         @RequestParam(required = false) String status) {
        return missionService.listMissions(auth == null ? null : auth.getName(), worldId, difficulty, status);
    }

    @GetMapping("/{missionId}")
    public MissionDto getMission(@PathVariable String missionId, Authentication auth) {
        return missionService.getMission(missionId, auth == null ? null : auth.getName());
    }

    @PostMapping("/{missionId}/submit")
    public MissionSubmitResponse submitMission(Authentication auth,
                                               @PathVariable String missionId,
                                               @Valid @RequestBody MissionSubmitRequest req) {
        return missionService.submitMission(auth.getName(), missionId, req);
    }
}
