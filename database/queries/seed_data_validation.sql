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
