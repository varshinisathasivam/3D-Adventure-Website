-- ============================================================================
-- VERDANTIA — TiDB Cloud Starter Compatible Index Migration
-- ============================================================================
-- Target: TiDB Cloud Starter (MySQL-compatible, no stored procedures / DELIMITER)
-- Verified syntax: CREATE INDEX IF NOT EXISTS ... ON table (columns)
-- Note: MySQL 8 migrations (002, 003, 004) remain unchanged for local MySQL 8.
-- ============================================================================

-- Indexes from Migrations 002 / 003
CREATE INDEX IF NOT EXISTS idx_leaderboard_overall_xp ON leaderboard (overall_xp DESC);
CREATE INDEX IF NOT EXISTS idx_leaderboard_weekly_xp ON leaderboard (weekly_xp DESC);
CREATE INDEX IF NOT EXISTS idx_missions_world_difficulty ON missions (world_id, difficulty);
CREATE INDEX IF NOT EXISTS idx_activity_user_created ON activity_logs (user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_companion_user_created ON companion_messages (user_id, created_at ASC);
CREATE INDEX IF NOT EXISTS idx_questions_mission_order ON mission_questions (mission_id, question_order ASC);
CREATE INDEX IF NOT EXISTS idx_um_user_completed ON user_missions (user_id, completed_at DESC);

-- Composite indexes from Migration 004
CREATE INDEX IF NOT EXISTS idx_missions_world_order ON missions (world_id, mission_order ASC);
CREATE INDEX IF NOT EXISTS idx_user_badges_user_unlocked ON user_badges (user_id, unlocked_at DESC);
CREATE INDEX IF NOT EXISTS idx_user_rewards_user_earned ON user_rewards (user_id, earned_at DESC);
CREATE INDEX IF NOT EXISTS idx_worlds_unlock_level ON worlds (unlock_level ASC);
