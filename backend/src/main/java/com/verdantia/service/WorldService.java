package com.verdantia.service;

import com.verdantia.dto.WorldDtos.WorldDto;
import com.verdantia.entity.GameProgress;
import com.verdantia.entity.Mission;
import com.verdantia.entity.User;
import com.verdantia.entity.World;
import com.verdantia.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WorldService {

    private final WorldRepository worldRepository;
    private final MissionRepository missionRepository;
    private final UserMissionRepository userMissionRepository;
    private final GameProgressRepository progressRepository;
    private final UserRepository userRepository;

    public WorldService(WorldRepository worldRepository,
                        MissionRepository missionRepository,
                        UserMissionRepository userMissionRepository,
                        GameProgressRepository progressRepository,
                        UserRepository userRepository) {
        this.worldRepository = worldRepository;
        this.missionRepository = missionRepository;
        this.userMissionRepository = userMissionRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
    }

    public List<WorldDto> listWorlds(String email) {
        User user = email == null ? null : userRepository.findByEmailIgnoreCase(email).orElse(null);
        int level = user == null ? 1 : progressRepository.findByUserId(user.getId()).map(GameProgress::getCurrentLevel).orElse(1);
        Set<String> completedIds = user == null ? Set.of() :
                userMissionRepository.findByUserId(user.getId()).stream()
                        .map(um -> um.getMission().getId())
                        .collect(Collectors.toSet());

        return worldRepository.findAll().stream()
                .map(world -> toDto(world, level, completedIds))
                .toList();
    }

    public WorldDto getWorld(String worldId, String email) {
        World world = worldRepository.findById(worldId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "World not found: " + worldId));
        User user = email == null ? null : userRepository.findByEmailIgnoreCase(email).orElse(null);
        int level = user == null ? 1 : progressRepository.findByUserId(user.getId()).map(GameProgress::getCurrentLevel).orElse(1);
        Set<String> completedIds = user == null ? Set.of() :
                userMissionRepository.findByUserId(user.getId()).stream()
                        .map(um -> um.getMission().getId())
                        .collect(Collectors.toSet());
        return toDto(world, level, completedIds);
    }

    private WorldDto toDto(World world, int level, Set<String> completedIds) {
        List<Mission> missions = missionRepository.findByWorldIdOrderByOrderAsc(world.getId());
        int total = missions.size();
        int completed = (int) missions.stream().filter(m -> completedIds.contains(m.getId())).count();
        int restorationPercent = total == 0 ? 0 : Math.round((completed * 100f) / total);
        boolean unlocked = level >= world.getUnlockLevel();

        return new WorldDto(
                world.getId(),
                world.getName(),
                world.getSubtitle(),
                world.getDescription(),
                world.getThemeColor(),
                world.getAccentColor(),
                world.getUnlockLevel(),
                world.getEnvironmentFocus(),
                restorationPercent,
                completed,
                total,
                unlocked
        );
    }
}
