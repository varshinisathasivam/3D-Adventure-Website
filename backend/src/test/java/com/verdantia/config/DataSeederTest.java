package com.verdantia.config;

import com.verdantia.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class DataSeederTest {

    @Autowired private DataSeeder dataSeeder;
    @Autowired private WorldRepository worldRepository;
    @Autowired private MissionRepository missionRepository;
    @Autowired private MissionQuestionRepository questionRepository;
    @Autowired private BadgeRepository badgeRepository;
    @Autowired private RewardRepository rewardRepository;

    @Test
    void seedsAllReferenceDataIdempotently() throws Exception {
        assertEquals(4L, worldRepository.count());
        assertEquals(20L, missionRepository.count());
        assertEquals(27L, questionRepository.count());
        assertEquals(8L, badgeRepository.count());
        assertEquals(5L, rewardRepository.count());

        dataSeeder.run();
        assertEquals(4L, worldRepository.count());
        assertEquals(20L, missionRepository.count());
        assertEquals(27L, questionRepository.count());
        assertEquals(8L, badgeRepository.count());
        assertEquals(5L, rewardRepository.count());
    }
}
