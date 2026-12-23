-- ============================================================================
-- VERDANTIA — Migration 004: Idempotent Composite Query Indexes (MySQL 8)
-- Optimizes ordered per-world mission lists, world unlock lookups, and user
-- badge/reward unlock timelines.
--
-- Idempotency:
-- MySQL 8 does not support `CREATE INDEX IF NOT EXISTS`. To make this
-- migration safe to re-run without triggering Error 1061 (Duplicate key name)
-- and without dropping any existing indexes, each index is checked in
-- `information_schema.statistics` before running dynamic `CREATE INDEX`.
-- ============================================================================

USE verdantia_db;

DROP PROCEDURE IF EXISTS ensure_composite_index_exists;

DELIMITER $$
CREATE PROCEDURE ensure_composite_index_exists(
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

-- Preserve all 4 composite indexes safely across repeated executions
CALL ensure_composite_index_exists('missions', 'idx_missions_world_order', '(world_id, mission_order ASC)');
CALL ensure_composite_index_exists('user_badges', 'idx_user_badges_user_unlocked', '(user_id, unlocked_at DESC)');
CALL ensure_composite_index_exists('user_rewards', 'idx_user_rewards_user_earned', '(user_id, earned_at DESC)');
CALL ensure_composite_index_exists('worlds', 'idx_worlds_unlock_level', '(unlock_level ASC)');

DROP PROCEDURE IF EXISTS ensure_composite_index_exists;
