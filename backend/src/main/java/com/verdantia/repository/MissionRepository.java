package com.verdantia.repository;

import com.verdantia.entity.Mission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MissionRepository extends JpaRepository<Mission, String> {
    List<Mission> findByWorldIdOrderByOrderAsc(String worldId);
    List<Mission> findAllByOrderByWorldIdAscOrderAsc();
}
