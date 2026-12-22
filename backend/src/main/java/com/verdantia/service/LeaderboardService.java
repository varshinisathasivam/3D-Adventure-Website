package com.verdantia.service;

import com.verdantia.dto.ApiDtos.LeaderboardEntryDto;
import com.verdantia.entity.LeaderboardEntry;
import com.verdantia.entity.User;
import com.verdantia.repository.LeaderboardRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;

    public LeaderboardService(LeaderboardRepository leaderboardRepository) {
        this.leaderboardRepository = leaderboardRepository;
    }

    public List<LeaderboardEntryDto> getLeaderboard(String period, User currentUser) {
        List<LeaderboardEntry> entries = "weekly".equalsIgnoreCase(period)
                ? leaderboardRepository.findAllByOrderByWeeklyXpDesc()
                : leaderboardRepository.findAllByOrderByOverallXpDesc();

        List<LeaderboardEntryDto> result = new ArrayList<>();
        int rank = 1;
        for (LeaderboardEntry e : entries) {
            boolean isMe = currentUser != null && e.getUser().getId().equals(currentUser.getId());
            result.add(new LeaderboardEntryDto(
                    rank++, e.getUser().getId(), e.getUsername(),
                    e.getAvatarColor(), e.getCharacterType(), e.getLevel(),
                    e.getWeeklyXp(), e.getOverallXp(), e.getMissionsCompleted(), isMe
            ));
        }
        return result;
    }
}
