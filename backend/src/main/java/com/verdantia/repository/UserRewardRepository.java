package com.verdantia.repository;

import com.verdantia.entity.UserReward;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRewardRepository extends JpaRepository<UserReward, Long> {
    List<UserReward> findByUserId(Long userId);
    boolean existsByUserIdAndRewardId(Long userId, String rewardId);
    void deleteByUserId(Long userId);
}
