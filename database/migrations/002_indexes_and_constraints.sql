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
