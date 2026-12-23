package com.verdantia.service;

import com.verdantia.dto.LeaderboardDtos.LeaderboardEntryDto;
import com.verdantia.entity.LeaderboardEntry;
import com.verdantia.entity.User;
import com.verdantia.repository.LeaderboardRepository;
import com.verdantia.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;
    private final UserRepository userRepository;

    public LeaderboardService(LeaderboardRepository leaderboardRepository, UserRepository userRepository) {
        this.leaderboardRepository = leaderboardRepository;
        this.userRepository = userRepository;
    }

    public List<LeaderboardEntryDto> getLeaderboard(String period, String email) {
        Long currentUserId = email == null ? null :
                userRepository.findByEmailIgnoreCase(email).map(User::getId).orElse(null);

        List<LeaderboardEntry> rows = "weekly".equalsIgnoreCase(period)
                ? leaderboardRepository.findAllByOrderByWeeklyXpDesc()
                : leaderboardRepository.findAllByOrderByOverallXpDesc();

        List<LeaderboardEntryDto> result = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            LeaderboardEntry row = rows.get(i);
            Long uid = row.getUser().getId();
            result.add(new LeaderboardEntryDto(
                    i + 1,
                    uid,
                    row.getUsername(),
                    row.getAvatarColor(),
                    row.getCharacterType(),
                    row.getLevel(),
                    row.getWeeklyXp(),
                    row.getOverallXp(),
                    row.getMissionsCompleted(),
                    currentUserId != null && currentUserId.equals(uid)
            ));
        }
        return result;
    }
}
