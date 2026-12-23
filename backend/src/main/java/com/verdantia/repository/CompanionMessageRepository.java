package com.verdantia.repository;

import com.verdantia.entity.CompanionMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CompanionMessageRepository extends JpaRepository<CompanionMessage, Long> {
    List<CompanionMessage> findByUserIdOrderByCreatedAtAsc(Long userId);
    void deleteByUserId(Long userId);
}
