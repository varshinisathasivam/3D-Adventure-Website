package com.verdantia.repository;

import com.verdantia.entity.World;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorldRepository extends JpaRepository<World, String> {
}
