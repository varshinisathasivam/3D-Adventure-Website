-- ============================================================================
-- VERDANTIA — Migration 002: Performance Indexes & Query Optimization
-- Safe to run and re-run on MySQL 8 (verdantia_db) without Error 1061.
-- ============================================================================

USE verdantia_db;

DROP PROCEDURE IF EXISTS ensure_migration_002_index;

DELIMITER $$
CREATE PROCEDURE ensure_migration_002_index(
    IN p_table_name VARCHAR(64),
    IN p_index_name VARCHAR(64),
    IN p_index_columns VARCHAR(255)
)
BEGIN
    DECLARE v_exists INT DEFAULT 0;
    SELECT COUNT(*) INTO v_exists
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = p_table_name
      AND index_name = p_index_name;

    IF v_exists = 0 THEN
        SET @ddl = CONCAT('CREATE INDEX ', p_index_name, ' ON ', p_table_name, ' ', p_index_columns);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- Optimize leaderboard sorting (Weekly & Overall)
CALL ensure_migration_002_index('leaderboard', 'idx_leaderboard_overall_xp', '(overall_xp DESC)');
CALL ensure_migration_002_index('leaderboard', 'idx_leaderboard_weekly_xp', '(weekly_xp DESC)');

-- Optimize mission filtering by world and difficulty
CALL ensure_migration_002_index('missions', 'idx_missions_world_difficulty', '(world_id, difficulty)');

-- Optimize recent activity feed per user
CALL ensure_migration_002_index('activity_logs', 'idx_activity_user_created', '(user_id, created_at DESC)');

-- Optimize companion chat history ordering per user
CALL ensure_migration_002_index('companion_messages', 'idx_companion_user_created', '(user_id, created_at ASC)');

-- Optimize mission question retrieval ordering
CALL ensure_migration_002_index('mission_questions', 'idx_questions_mission_order', '(mission_id, question_order ASC)');

-- Optimize user mission completion history lookups
CALL ensure_migration_002_index('user_missions', 'idx_um_user_completed', '(user_id, completed_at DESC)');

DROP PROCEDURE IF EXISTS ensure_migration_002_index;
