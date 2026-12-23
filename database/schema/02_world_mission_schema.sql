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
