package com.verdantia.controller;

import com.verdantia.dto.ApiDtos.WorldDto;
import com.verdantia.entity.User;
import com.verdantia.service.AuthService;
import com.verdantia.service.WorldService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/worlds")
public class WorldController {

    private final WorldService worldService;
    private final AuthService authService;

    public WorldController(WorldService worldService, AuthService authService) {
        this.worldService = worldService;
        this.authService = authService;
    }

    @GetMapping
    public List<WorldDto> listWorlds(Authentication auth) {
        User user = (auth != null && auth.isAuthenticated()) ? authService.requireUserByEmail(auth.getName()) : null;
        return worldService.getWorlds(user);
    }

    @GetMapping("/{worldId}")
    public WorldDto getWorld(@PathVariable String worldId, Authentication auth) {
        User user = (auth != null && auth.isAuthenticated()) ? authService.requireUserByEmail(auth.getName()) : null;
        return worldService.getWorld(worldId, user);
    }
}
