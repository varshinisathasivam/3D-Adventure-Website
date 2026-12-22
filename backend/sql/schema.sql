-- ============================================================================
-- VERDANTIA: The Living Planet — MySQL 8 Database Schema (verdantia_db)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS verdantia_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE verdantia_db;

-- 1. users
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(32) NOT NULL DEFAULT 'USER',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. user_profiles
CREATE TABLE IF NOT EXISTS user_profiles (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  username VARCHAR(80) NOT NULL,
  bio VARCHAR(255) NULL,
  selected_world VARCHAR(40) NOT NULL DEFAULT 'forest',
  avatar_saved BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. avatars
CREATE TABLE IF NOT EXISTS avatars (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  character_type VARCHAR(32) NOT NULL DEFAULT 'ranger',
  outfit_color VARCHAR(16) NOT NULL DEFAULT '#10b981',
  hair_color VARCHAR(16) NOT NULL DEFAULT '#1e293b',
  skin_tone VARCHAR(16) NOT NULL DEFAULT '#f1c27d',
  hairstyle VARCHAR(32) NOT NULL DEFAULT 'short',
  accessory VARCHAR(32) NOT NULL DEFAULT 'leaf-crown',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_avatar_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. worlds
CREATE TABLE IF NOT EXISTS worlds (
  id VARCHAR(40) PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  subtitle VARCHAR(140) NOT NULL,
  description TEXT NOT NULL,
  theme_color VARCHAR(16) NOT NULL,
  accent_color VARCHAR(16) NOT NULL,
  unlock_level INT NOT NULL DEFAULT 1,
  environment_focus VARCHAR(255) NOT NULL
);

-- 5. missions
CREATE TABLE IF NOT EXISTS missions (
  id VARCHAR(40) PRIMARY KEY,
  world_id VARCHAR(40) NOT NULL,
  mission_order INT NOT NULL,
  title VARCHAR(140) NOT NULL,
  short_description VARCHAR(255) NOT NULL,
  instructions TEXT NOT NULL,
  difficulty VARCHAR(20) NOT NULL,
  xp_reward INT NOT NULL,
  eco_impact_points INT NOT NULL DEFAULT 20,
  location_label VARCHAR(100) NOT NULL,
  coord_x DOUBLE NOT NULL DEFAULT 0,
  coord_y DOUBLE NOT NULL DEFAULT 0,
  coord_z DOUBLE NOT NULL DEFAULT 0,
  CONSTRAINT fk_mission_world FOREIGN KEY (world_id) REFERENCES worlds(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS mission_questions (
  id VARCHAR(40) PRIMARY KEY,
  mission_id VARCHAR(40) NOT NULL,
  question_order INT NOT NULL,
  prompt TEXT NOT NULL,
  options_json TEXT NOT NULL,
  correct_index INT NOT NULL,
  explanation TEXT NOT NULL,
  CONSTRAINT fk_question_mission FOREIGN KEY (mission_id) REFERENCES missions(id) ON DELETE CASCADE
);

-- 6. user_missions
CREATE TABLE IF NOT EXISTS user_missions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  mission_id VARCHAR(40) NOT NULL,
  score INT NOT NULL,
  total_questions INT NOT NULL,
  xp_awarded INT NOT NULL,
  completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_user_mission (user_id, mission_id),
  CONSTRAINT fk_um_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_um_mission FOREIGN KEY (mission_id) REFERENCES missions(id) ON DELETE CASCADE
);

-- 7. game_progress
CREATE TABLE IF NOT EXISTS game_progress (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  total_xp INT NOT NULL DEFAULT 0,
  current_level INT NOT NULL DEFAULT 1,
  completed_missions_count INT NOT NULL DEFAULT 0,
  completed_worlds_count INT NOT NULL DEFAULT 0,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_progress_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 8. rewards
CREATE TABLE IF NOT EXISTS rewards (
  id VARCHAR(50) PRIMARY KEY,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(255) NOT NULL,
  xp_bonus INT NOT NULL DEFAULT 0,
  requirement_type VARCHAR(40) NOT NULL,
  requirement_value INT NOT NULL DEFAULT 1
);

-- 9. user_rewards
CREATE TABLE IF NOT EXISTS user_rewards (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  reward_id VARCHAR(50) NOT NULL,
  earned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_user_reward (user_id, reward_id),
  CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_ur_reward FOREIGN KEY (reward_id) REFERENCES rewards(id) ON DELETE CASCADE
);

-- 10. badges
CREATE TABLE IF NOT EXISTS badges (
  id VARCHAR(50) PRIMARY KEY,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(255) NOT NULL,
  icon VARCHAR(40) NOT NULL,
  category VARCHAR(30) NOT NULL,
  requirement_text VARCHAR(160) NOT NULL,
  color VARCHAR(16) NOT NULL
);

-- 11. user_badges
CREATE TABLE IF NOT EXISTS user_badges (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  badge_id VARCHAR(50) NOT NULL,
  unlocked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_user_badge (user_id, badge_id),
  CONSTRAINT fk_ub_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_ub_badge FOREIGN KEY (badge_id) REFERENCES badges(id) ON DELETE CASCADE
);

-- 12. leaderboard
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

-- 13. user_settings
CREATE TABLE IF NOT EXISTS user_settings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  sound_enabled BOOLEAN NOT NULL DEFAULT TRUE,
  graphics_quality VARCHAR(16) NOT NULL DEFAULT 'medium',
  reduced_motion BOOLEAN NOT NULL DEFAULT FALSE,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_settings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Supporting: activity_logs & companion_messages
CREATE TABLE IF NOT EXISTS activity_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  type VARCHAR(30) NOT NULL,
  title VARCHAR(140) NOT NULL,
  detail VARCHAR(255) NOT NULL,
  xp_earned INT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_activity_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS companion_messages (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  sender VARCHAR(20) NOT NULL,
  text TEXT NOT NULL,
  action_tip VARCHAR(255) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_companion_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
