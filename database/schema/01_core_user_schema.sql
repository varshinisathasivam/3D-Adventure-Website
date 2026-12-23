-- ============================================================================
-- VERDANTIA: The Living Planet — Core User Schema (MySQL 8 / verdantia_db)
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
