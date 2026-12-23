-- ============================================================================
-- VERDANTIA — XP, Level, and Score Consistency Validation (MySQL 8, Read-Only)
-- Expect 0 rows returned for every anomaly query.
-- ============================================================================

USE verdantia_db;

-- 1. Negative XP or invalid quiz scores
SELECT id, user_id, mission_id, score, total_questions, xp_awarded
FROM user_missions
WHERE score < 0 OR score > total_questions OR total_questions <= 0 OR xp_awarded < 0;

SELECT id, user_id, total_xp, current_level, completed_missions_count
FROM game_progress
WHERE total_xp < 0 OR current_level < 1 OR completed_missions_count < 0;

-- 2. Verify current_level matches LevelCalculator thresholds (0, 150, 350, 600, 900, 1250, 1650, 2100)
SELECT user_id, total_xp, current_level,
       CASE
           WHEN total_xp >= 2100 THEN 8
           WHEN total_xp >= 1650 THEN 7
           WHEN total_xp >= 1250 THEN 6
           WHEN total_xp >= 900  THEN 5
           WHEN total_xp >= 600  THEN 4
           WHEN total_xp >= 350  THEN 3
           WHEN total_xp >= 150  THEN 2
           ELSE 1
       END AS expected_level
FROM game_progress
HAVING current_level <> expected_level;
