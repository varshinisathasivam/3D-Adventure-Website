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
