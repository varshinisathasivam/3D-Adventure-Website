-- ============================================================================
-- VERDANTIA: The Living Planet — World & Mission Schema (MySQL 8)
-- ============================================================================

USE verdantia_db;

-- 1. worlds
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

-- 2. missions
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

-- 3. mission_questions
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

-- 4. user_missions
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

-- 5. game_progress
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
