-- ============================================================================
-- VERDANTIA — Query Execution Plan & Index Usage Checks (MySQL 8)
-- Verifies secondary indexes are used for leaderboard, missions, and feeds.
-- ============================================================================

USE verdantia_db;

EXPLAIN SELECT user_id, username, overall_xp, weekly_xp, level, missions_completed
FROM leaderboard
ORDER BY overall_xp DESC
LIMIT 50;

EXPLAIN SELECT user_id, username, weekly_xp, overall_xp, level
FROM leaderboard
ORDER BY weekly_xp DESC
LIMIT 50;

EXPLAIN SELECT id, title, difficulty, xp_reward
FROM missions
WHERE world_id = 'forest' AND difficulty = 'Easy';

EXPLAIN SELECT id, type, title, xp_earned, created_at
FROM activity_logs
WHERE user_id = 1
ORDER BY created_at DESC
LIMIT 20;

EXPLAIN SELECT id, sender, text, created_at
FROM companion_messages
WHERE user_id = 1
ORDER BY created_at ASC;
