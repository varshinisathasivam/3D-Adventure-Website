package com.verdantia.repository;

import com.verdantia.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByUserId(Long userId);
}
