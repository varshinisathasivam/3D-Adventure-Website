package com.verdantia.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.verdantia.dto.ApiDtos.*;
import com.verdantia.entity.*;
import com.verdantia.exception.ApiException;
import com.verdantia.repository.*;
import com.verdantia.util.LevelCalculator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MissionService {

    private final MissionRepository missionRepository;
    private final MissionQuestionRepository questionRepository;
    private final UserMissionRepository userMissionRepository;
    private final GameProgressRepository progressRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final ActivityLogRepository activityRepository;
    private final RewardService rewardService;
    private final ObjectMapper objectMapper;

    public MissionService(MissionRepository missionRepository,
                          MissionQuestionRepository questionRepository,
                          UserMissionRepository userMissionRepository,
                          GameProgressRepository progressRepository,
                          LeaderboardRepository leaderboardRepository,
                          ActivityLogRepository activityRepository,
                          RewardService rewardService,
                          ObjectMapper objectMapper) {
        this.missionRepository = missionRepository;
        this.questionRepository = questionRepository;
        this.userMissionRepository = userMissionRepository;
        this.progressRepository = progressRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.activityRepository = activityRepository;
        this.rewardService = rewardService;
        this.objectMapper = objectMapper;
    }

    public List<MissionDto> listMissions(String worldId, String difficulty, String status, User user) {
        Set<String> completedIds = user == null ? Set.of() : userMissionRepository.findByUserId(user.getId())
                .stream().map(um -> um.getMission().getId()).collect(Collectors.toSet());

        List<Mission> missions = (worldId != null && !worldId.isBlank() && !"all".equalsIgnoreCase(worldId))
                ? missionRepository.findByWorldIdOrderByOrderAsc(worldId)
                : missionRepository.findAllByOrderByWorldIdAscOrderAsc();

        return missions.stream()
                .filter(m -> difficulty == null || difficulty.isBlank() || "all".equalsIgnoreCase(difficulty)
                        || m.getDifficulty().equalsIgnoreCase(difficulty))
                .filter(m -> {
                    if (status == null || status.isBlank() || "all".equalsIgnoreCase(status)) return true;
                    boolean done = completedIds.contains(m.getId());
                    return "completed".equalsIgnoreCase(status) ? done : !done;
                })
                .map(m -> toDto(m, completedIds.contains(m.getId())))
                .toList();
    }

    public MissionDto getMission(String missionId, User user) {
        Mission m = missionRepository.findById(missionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Mission not found: " + missionId));
        boolean done = user != null && userMissionRepository.existsByUserIdAndMissionId(user.getId(), missionId);
        return toDto(m, done);
    }

    @Transactional
    public MissionSubmitResponse submitMission(String missionId, MissionSubmitRequest req, User user) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Mission not found: " + missionId));
        List<MissionQuestion> questions = questionRepository.findByMissionIdOrderByQuestionOrderAsc(missionId);
        if (questions.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mission has no questions configured.");
        }

        GameProgress progress = progressRepository.findByUserId(user.getId()).orElseGet(() -> {
            GameProgress gp = new GameProgress();
            gp.setUser(user);
            return progressRepository.save(gp);
        });

        int unlockLevel = mission.getWorld().getUnlockLevel();
        if (progress.getCurrentLevel() < unlockLevel) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    mission.getWorld().getName() + " unlocks at Level " + unlockLevel + "."
            );
        }

        int score = 0;
        List<QuestionResultDto> qResults = new ArrayList<>();
        for (MissionQuestion q : questions) {
            List<String> options = parseOptions(q.getOptionsJson());
            Integer chosen = req.answers().get(q.getId());
            if (chosen != null && (chosen < 0 || chosen >= options.size())) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid answer option index for question: " + q.getId()
                );
            }
            boolean correct = chosen != null && chosen == q.getCorrectIndex();
            if (correct) score++;
            qResults.add(new QuestionResultDto(q.getId(), correct, q.getCorrectIndex(), q.getExplanation()));
        }

        int required = (int) Math.ceil(questions.size() * 0.6);
        boolean passed = score >= required;
        boolean alreadyCompleted = userMissionRepository.existsByUserIdAndMissionId(user.getId(), missionId);

        if (!passed || alreadyCompleted) {
            return new MissionSubmitResponse(
                    passed, alreadyCompleted, score, questions.size(),
                    0, progress.getTotalXp(), progress.getCurrentLevel(), false,
                    List.of(), List.of(), qResults
            );
        }

        int xpAwarded = mission.getXpReward();
        userMissionRepository.save(new UserMission(user, mission, score, questions.size(), xpAwarded));

        int prevLevel = progress.getCurrentLevel();
        int newXp = progress.getTotalXp() + xpAwarded;
        int newLevel = LevelCalculator.calculateLevel(newXp);
        boolean leveledUp = newLevel > prevLevel;

        List<UserMission> allDone = userMissionRepository.findByUserId(user.getId());
        Map<String, Long> byWorld = allDone.stream()
                .collect(Collectors.groupingBy(um -> um.getMission().getWorld().getId(), Collectors.counting()));
        int completedWorlds = (int) byWorld.values().stream().filter(c -> c >= 5).count();

        progress.setTotalXp(newXp);
        progress.setCurrentLevel(newLevel);
        progress.setCompletedMissionsCount(allDone.size());
        progress.setCompletedWorldsCount(completedWorlds);
        progressRepository.save(progress);

        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
            lb.setOverallXp(newXp);
            lb.setWeeklyXp(lb.getWeeklyXp() + xpAwarded);
            lb.setLevel(newLevel);
            lb.setMissionsCompleted(allDone.size());
            leaderboardRepository.save(lb);
        });

        activityRepository.save(new ActivityLog(user, "mission",
                "Completed: " + mission.getTitle(),
                mission.getWorld().getName() + " • +" + xpAwarded + " XP", xpAwarded));

        if (leveledUp) {
            activityRepository.save(new ActivityLog(user, "level",
                    "Reached Level " + newLevel + "!",
                    "New planetary milestones unlocked.", null));
        }

        // Evaluate rewards BEFORE badges so reward bonus XP counts toward XP badges (e.g., xp-500).
        List<String> newRewards = rewardService.evaluateAndGrantRewards(user);
        List<String> newBadges = rewardService.evaluateAndGrantBadges(user);

        GameProgress refreshed = progressRepository.findByUserId(user.getId()).orElse(progress);
        return new MissionSubmitResponse(
                true, false, score, questions.size(),
                xpAwarded, refreshed.getTotalXp(), refreshed.getCurrentLevel(),
                refreshed.getCurrentLevel() > prevLevel,
                newBadges, newRewards, qResults
        );
    }

    private MissionDto toDto(Mission m, boolean completed) {
        List<MissionQuestionDto> qDtos = questionRepository.findByMissionIdOrderByQuestionOrderAsc(m.getId())
                .stream()
                .map(q -> new MissionQuestionDto(q.getId(), q.getPrompt(), parseOptions(q.getOptionsJson()), q.getExplanation()))
                .toList();
        return new MissionDto(
                m.getId(), m.getWorld().getId(), m.getOrder(), m.getTitle(),
                m.getShortDescription(), m.getInstructions(), m.getDifficulty(),
                m.getXpReward(), m.getEcoImpactPoints(), m.getLocationLabel(),
                new double[]{m.getCoordX(), m.getCoordY(), m.getCoordZ()},
                completed, qDtos
        );
    }

    private List<String> parseOptions(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}
