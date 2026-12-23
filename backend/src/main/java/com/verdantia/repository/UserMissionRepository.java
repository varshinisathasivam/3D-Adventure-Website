package com.verdantia.repository;

import com.verdantia.entity.UserMission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserMissionRepository extends JpaRepository<UserMission, Long> {
    List<UserMission> findByUserId(Long userId);
    boolean existsByUserIdAndMissionId(Long userId, String missionId);
    void deleteByUserId(Long userId);
}
