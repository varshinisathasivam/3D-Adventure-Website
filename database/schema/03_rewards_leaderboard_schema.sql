-- ============================================================================
-- VERDANTIA: The Living Planet — Rewards, Badges & Leaderboard Schema (MySQL 8)
-- ============================================================================

USE verdantia_db;

-- 1. rewards
CREATE TABLE IF NOT EXISTS rewards (
  id VARCHAR(50) PRIMARY KEY,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(255) NOT NULL,
  xp_bonus INT NOT NULL DEFAULT 0,
  requirement_type VARCHAR(40) NOT NULL,
  requirement_value INT NOT NULL DEFAULT 1
);

-- 2. user_rewards
CREATE TABLE IF NOT EXISTS user_rewards (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  reward_id VARCHAR(50) NOT NULL,
  earned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_user_reward (user_id, reward_id),
  CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_ur_reward FOREIGN KEY (reward_id) REFERENCES rewards(id) ON DELETE CASCADE
);

-- 3. badges
CREATE TABLE IF NOT EXISTS badges (
  id VARCHAR(50) PRIMARY KEY,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(255) NOT NULL,
  icon VARCHAR(40) NOT NULL,
  category VARCHAR(30) NOT NULL,
  requirement_text VARCHAR(160) NOT NULL,
  color VARCHAR(16) NOT NULL
);

-- 4. user_badges
CREATE TABLE IF NOT EXISTS user_badges (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  badge_id VARCHAR(50) NOT NULL,
  unlocked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_user_badge (user_id, badge_id),
  CONSTRAINT fk_ub_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_ub_badge FOREIGN KEY (badge_id) REFERENCES badges(id) ON DELETE CASCADE
);

-- 5. leaderboard
CREATE TABLE IF NOT EXISTS leaderboard (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  username VARCHAR(80) NOT NULL,
  avatar_color VARCHAR(16) NOT NULL,
  character_type VARCHAR(32) NOT NULL,
  level INT NOT NULL DEFAULT 1,
  weekly_xp INT NOT NULL DEFAULT 0,
  overall_xp INT NOT NULL DEFAULT 0,
  missions_completed INT NOT NULL DEFAULT 0,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_leaderboard_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
