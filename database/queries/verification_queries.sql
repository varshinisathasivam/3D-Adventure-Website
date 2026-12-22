-- ============================================================================
-- VERDANTIA — Database Verification & Health-Check Queries (MySQL Workbench)
-- ============================================================================

USE verdantia_db;

-- 1. List all tables in verdantia_db
SHOW TABLES;

-- 2. Verify row counts across reference & user tables
SELECT 'worlds' AS table_name, COUNT(*) AS row_count FROM worlds
UNION ALL SELECT 'missions', COUNT(*) FROM missions
UNION ALL SELECT 'mission_questions', COUNT(*) FROM mission_questions
UNION ALL SELECT 'badges', COUNT(*) FROM badges
UNION ALL SELECT 'rewards', COUNT(*) FROM rewards
UNION ALL SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'user_missions', COUNT(*) FROM user_missions
UNION ALL SELECT 'user_badges', COUNT(*) FROM user_badges
UNION ALL SELECT 'user_rewards', COUNT(*) FROM user_rewards
UNION ALL SELECT 'leaderboard', COUNT(*) FROM leaderboard;

-- 3. Check overall leaderboard ordering
SELECT username, level, overall_xp, weekly_xp, missions_completed
FROM leaderboard
ORDER BY overall_xp DESC;

-- 4. Check mission counts per world
SELECT world_id, COUNT(*) AS mission_count
FROM missions
GROUP BY world_id;

-- 5. Verify no duplicate mission completions exist
SELECT user_id, mission_id, COUNT(*) AS duplicates
FROM user_missions
GROUP BY user_id, mission_id
HAVING COUNT(*) > 1;
