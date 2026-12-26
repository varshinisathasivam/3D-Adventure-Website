package com.verdantia.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.verdantia.dto.MissionDtos.*;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.util.LevelCalculator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
    private final UserRepository userRepository;
    private final RewardService rewardService;
    private final ObjectMapper objectMapper;

    public MissionService(MissionRepository missionRepository,
                          MissionQuestionRepository questionRepository,
                          UserMissionRepository userMissionRepository,
                          GameProgressRepository progressRepository,
                          LeaderboardRepository leaderboardRepository,
                          ActivityLogRepository activityRepository,
                          UserRepository userRepository,
                          RewardService rewardService,
                          ObjectMapper objectMapper) {
        this.missionRepository = missionRepository;
        this.questionRepository = questionRepository;
        this.userMissionRepository = userMissionRepository;
        this.progressRepository = progressRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.rewardService = rewardService;
        this.objectMapper = objectMapper;
    }

    public List<MissionDto> listMissions(String email, String worldId, String difficulty, String status) {
        Set<String> completedIds = resolveCompletedIds(email);
        return missionRepository.findAllByOrderByWorldIdAscOrderAsc().stream()
                .filter(m -> worldId == null || worldId.isBlank() || "all".equalsIgnoreCase(worldId)
                        || m.getWorld().getId().equalsIgnoreCase(worldId))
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

    public MissionDto getMission(String missionId, String email) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission not found: " + missionId));
        boolean completed = resolveCompletedIds(email).contains(missionId);
        return toDto(mission, completed);
    }

    @Transactional
    public MissionSubmitResponse submitMission(String email, String missionId, MissionSubmitRequest req) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission not found: " + missionId));
        GameProgress progress = progressRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Progress not found."));

        if (progress.getCurrentLevel() < mission.getWorld().getUnlockLevel()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    mission.getWorld().getName() + " unlocks at Level " + mission.getWorld().getUnlockLevel() + ".");
        }

        List<MissionQuestion> questions = questionRepository.findByMissionIdOrderByQuestionOrderAsc(missionId);
        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mission has no configured questions.");
        }

        int score = 0;
        List<QuestionResultDto> results = new ArrayList<>();
        for (MissionQuestion q : questions) {
            Integer chosen = req.answers().get(q.getId());
            if (chosen == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing answer for question: " + q.getId());
            }
            List<String> options = parseOptions(q.getOptionsJson());
            if (chosen < 0 || chosen >= options.size()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid answer option index for question: " + q.getId());
            }
            boolean correct = chosen == q.getCorrectIndex();
            if (correct) score++;
            results.add(new QuestionResultDto(q.getId(), correct, q.getCorrectIndex(), q.getExplanation()));
        }

        int totalQuestions = questions.size();
        boolean passed = (score * 100.0 / totalQuestions) >= 60.0;
        boolean alreadyCompleted = userMissionRepository.existsByUserIdAndMissionId(user.getId(), missionId);

        int xpAwarded = 0;
        int prevLevel = progress.getCurrentLevel();
        List<String> newlyUnlockedBadges = List.of();
        List<String> newlyEarnedRewards = List.of();

        if (passed && !alreadyCompleted) {
            xpAwarded = mission.getXpReward();
            userMissionRepository.save(new UserMission(user, mission, score, totalQuestions, xpAwarded));

            int newXp = progress.getTotalXp() + xpAwarded;
            int newLevel = LevelCalculator.calculateLevel(newXp);
            progress.setTotalXp(newXp);
            progress.setCurrentLevel(newLevel);
            progress.setCompletedMissionsCount(progress.getCompletedMissionsCount() + 1);
            progressRepository.save(progress);

            leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
                lb.setOverallXp(newXp);
                lb.setWeeklyXp(lb.getWeeklyXp() + mission.getXpReward());
                lb.setLevel(newLevel);
                lb.setMissionsCompleted(progress.getCompletedMissionsCount());
                leaderboardRepository.save(lb);
            });

            activityRepository.save(new ActivityLog(user, "mission", "Completed: " + mission.getTitle(),
                    mission.getWorld().getName() + " (" + score + "/" + totalQuestions + " correct)", xpAwarded));

            RewardService.EvaluationOutcome outcome = rewardService.evaluateAll(user, progress);
            newlyUnlockedBadges = outcome.newlyUnlockedBadges();
            newlyEarnedRewards = outcome.newlyEarnedRewards();
        }

        return new MissionSubmitResponse(
                passed,
                alreadyCompleted,
                score,
                totalQuestions,
                xpAwarded,
                progress.getTotalXp(),
                progress.getCurrentLevel(),
                progress.getCurrentLevel() > prevLevel,
                newlyUnlockedBadges,
                newlyEarnedRewards,
                results
        );
    }

    private Set<String> resolveCompletedIds(String email) {
        if (email == null) return Set.of();
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) return Set.of();
        return userMissionRepository.findByUserId(user.getId()).stream()
                .map(um -> um.getMission().getId())
                .collect(Collectors.toSet());
    }

    private MissionDto toDto(Mission m, boolean completed) {
        List<MissionQuestionDto> qs = questionRepository.findByMissionIdOrderByQuestionOrderAsc(m.getId()).stream()
                .map(q -> new MissionQuestionDto(q.getId(), q.getPrompt(), parseOptions(q.getOptionsJson()), q.getExplanation()))
                .toList();
        return new MissionDto(
                m.getId(), m.getWorld().getId(), m.getOrder(), m.getTitle(),
                m.getShortDescription(), m.getInstructions(), m.getDifficulty(),
                m.getXpReward(), m.getEcoImpactPoints(), m.getLocationLabel(),
                new double[]{m.getCoordX(), m.getCoordY(), m.getCoordZ()},
                completed, qs
        );
    }

    private List<String> parseOptions(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return List.of();
        }
    }
}
