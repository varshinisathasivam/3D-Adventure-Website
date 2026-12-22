package com.verdantia.repository;

import com.verdantia.entity.MissionQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MissionQuestionRepository extends JpaRepository<MissionQuestion, String> {
    List<MissionQuestion> findByMissionIdOrderByQuestionOrderAsc(String missionId);
}
