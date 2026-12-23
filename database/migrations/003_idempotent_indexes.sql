-- ============================================================================
-- VERDANTIA — Migration 003: Idempotent Secondary Index Helper (MySQL 8)
-- Safe to re-run multiple times without Error 1061 (Duplicate key name).
-- ============================================================================

USE verdantia_db;

DROP PROCEDURE IF EXISTS ensure_index_exists;

DELIMITER $$
CREATE PROCEDURE ensure_index_exists(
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

CALL ensure_index_exists('leaderboard', 'idx_leaderboard_overall_xp', '(overall_xp DESC)');
CALL ensure_index_exists('leaderboard', 'idx_leaderboard_weekly_xp', '(weekly_xp DESC)');
CALL ensure_index_exists('missions', 'idx_missions_world_difficulty', '(world_id, difficulty)');
CALL ensure_index_exists('activity_logs', 'idx_activity_user_created', '(user_id, created_at DESC)');
CALL ensure_index_exists('companion_messages', 'idx_companion_user_created', '(user_id, created_at ASC)');
CALL ensure_index_exists('mission_questions', 'idx_questions_mission_order', '(mission_id, question_order ASC)');
CALL ensure_index_exists('user_missions', 'idx_um_user_completed', '(user_id, completed_at DESC)');

DROP PROCEDURE IF EXISTS ensure_index_exists;
