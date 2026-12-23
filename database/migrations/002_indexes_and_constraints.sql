-- ============================================================================
-- VERDANTIA — Migration 002: Performance Indexes & Query Optimization
-- Safe to run on MySQL 8 (verdantia_db).
-- ============================================================================

USE verdantia_db;

-- Optimize leaderboard sorting (Weekly & Overall)
CREATE INDEX idx_leaderboard_overall_xp ON leaderboard (overall_xp DESC);
CREATE INDEX idx_leaderboard_weekly_xp ON leaderboard (weekly_xp DESC);

-- Optimize mission filtering by world and difficulty
CREATE INDEX idx_missions_world_difficulty ON missions (world_id, difficulty);

-- Optimize recent activity feed per user
CREATE INDEX idx_activity_user_created ON activity_logs (user_id, created_at DESC);

-- Optimize companion chat history ordering per user
CREATE INDEX idx_companion_user_created ON companion_messages (user_id, created_at ASC);

-- Optimize mission question retrieval ordering
CREATE INDEX idx_questions_mission_order ON mission_questions (mission_id, question_order ASC);

-- Optimize user mission completion history lookups
CREATE INDEX idx_um_user_completed ON user_missions (user_id, completed_at DESC);
