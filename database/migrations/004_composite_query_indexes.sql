-- ============================================================================
-- VERDANTIA — Migration 004: Composite Query Optimization Indexes (MySQL 8)
-- Optimizes ordered per-world mission lists and user unlock timelines.
-- ============================================================================

USE verdantia_db;

CREATE INDEX idx_missions_world_order ON missions (world_id, mission_order ASC);
CREATE INDEX idx_user_badges_user_unlocked ON user_badges (user_id, unlocked_at DESC);
CREATE INDEX idx_user_rewards_user_earned ON user_rewards (user_id, earned_at DESC);
CREATE INDEX idx_worlds_unlock_level ON worlds (unlock_level ASC);
