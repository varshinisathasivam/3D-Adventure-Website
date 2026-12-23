-- ============================================================================
-- VERDANTIA — Seed Data Completeness & JSON Validation (MySQL 8, Read-Only)
-- ============================================================================

USE verdantia_db;

-- 1. Expected reference counts (4 worlds, 8 badges, 5 rewards)
SELECT 'worlds_count_ok' AS check_name, COUNT(*) = 4 AS passed, COUNT(*) AS actual_count FROM worlds;
SELECT 'badges_count_ok' AS check_name, COUNT(*) = 8 AS passed, COUNT(*) AS actual_count FROM badges;
SELECT 'rewards_count_ok' AS check_name, COUNT(*) = 5 AS passed, COUNT(*) AS actual_count FROM rewards;

-- 2. Verify all 4 required world IDs exist
SELECT expected_id
FROM (
    SELECT 'forest' AS expected_id
    UNION ALL SELECT 'ocean'
    UNION ALL SELECT 'desert'
    UNION ALL SELECT 'future-city'
) expected
LEFT JOIN worlds w ON w.id = expected.expected_id
WHERE w.id IS NULL;

-- 3. Verify 5 missions per world (20 total) and 27 quiz questions
SELECT world_id, COUNT(*) AS mission_count
FROM missions
GROUP BY world_id
HAVING COUNT(*) <> 5;

SELECT 'missions_count_ok' AS check_name, COUNT(*) = 20 AS passed, COUNT(*) AS actual_count FROM missions;
SELECT 'questions_count_ok' AS check_name, COUNT(*) = 27 AS passed, COUNT(*) AS actual_count FROM mission_questions;

-- 4. Validate JSON options array and correct_index bounds (MySQL 8 JSON functions)
SELECT id, mission_id, correct_index, options_json
FROM mission_questions
WHERE JSON_VALID(options_json) = 0
   OR JSON_LENGTH(options_json) < 2
   OR correct_index < 0
   OR correct_index >= JSON_LENGTH(options_json);
