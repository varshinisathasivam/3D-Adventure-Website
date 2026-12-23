package com.verdantia.controller;

import com.verdantia.dto.WorldDtos.WorldDto;
import com.verdantia.service.WorldService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/worlds")
public class WorldController {

    private final WorldService worldService;

    public WorldController(WorldService worldService) {
        this.worldService = worldService;
    }

    @GetMapping
    public List<WorldDto> listWorlds(Authentication auth) {
        return worldService.listWorlds(auth == null ? null : auth.getName());
    }

    @GetMapping("/{worldId}")
    public WorldDto getWorld(@PathVariable String worldId, Authentication auth) {
        return worldService.getWorld(worldId, auth == null ? null : auth.getName());
    }
}
