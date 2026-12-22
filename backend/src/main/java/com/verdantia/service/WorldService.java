package com.verdantia.service;

import com.verdantia.dto.ApiDtos.WorldDto;
import com.verdantia.entity.GameProgress;
import com.verdantia.entity.User;
import com.verdantia.entity.World;
import com.verdantia.exception.ApiException;
import com.verdantia.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorldService {

    private final WorldRepository worldRepository;
    private final MissionRepository missionRepository;
    private final UserMissionRepository userMissionRepository;
    private final GameProgressRepository progressRepository;

    public WorldService(WorldRepository worldRepository,
                        MissionRepository missionRepository,
                        UserMissionRepository userMissionRepository,
                        GameProgressRepository progressRepository) {
        this.worldRepository = worldRepository;
        this.missionRepository = missionRepository;
        this.userMissionRepository = userMissionRepository;
        this.progressRepository = progressRepository;
    }

    public List<WorldDto> getWorlds(User user) {
        int level = user == null ? 1 : progressRepository.findByUserId(user.getId())
                .map(GameProgress::getCurrentLevel).orElse(1);
        Set<String> doneIds = user == null ? Set.of() : userMissionRepository.findByUserId(user.getId())
                .stream().map(um -> um.getMission().getId()).collect(Collectors.toSet());

        return worldRepository.findAll().stream()
                .map(w -> toDto(w, level, doneIds))
                .toList();
    }

    public WorldDto getWorld(String worldId, User user) {
        World w = worldRepository.findById(worldId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "World not found: " + worldId));
        int level = user == null ? 1 : progressRepository.findByUserId(user.getId())
                .map(GameProgress::getCurrentLevel).orElse(1);
        Set<String> doneIds = user == null ? Set.of() : userMissionRepository.findByUserId(user.getId())
                .stream().map(um -> um.getMission().getId()).collect(Collectors.toSet());
        return toDto(w, level, doneIds);
    }

    private WorldDto toDto(World w, int playerLevel, Set<String> doneIds) {
        var worldMissions = missionRepository.findByWorldIdOrderByOrderAsc(w.getId());
        int total = worldMissions.size();
        int done = (int) worldMissions.stream().filter(m -> doneIds.contains(m.getId())).count();
        int pct = total == 0 ? 0 : Math.round((done * 100f) / total);
        return new WorldDto(
                w.getId(), w.getName(), w.getSubtitle(), w.getDescription(),
                w.getThemeColor(), w.getAccentColor(), w.getUnlockLevel(),
                w.getEnvironmentFocus(), pct, done, total, playerLevel >= w.getUnlockLevel()
        );
    }
}
