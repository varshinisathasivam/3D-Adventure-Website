-- ============================================================================
-- VERDANTIA — MySQL 8 Database Health-Check & Storage Metrics (Read-Only)
-- ============================================================================

USE verdantia_db;

-- 1. MySQL version & database charset/collation
SELECT VERSION() AS mysql_version, DATABASE() AS active_schema, @@character_set_database AS charset, @@collation_database AS collation_name;

-- 2. Table engine, estimated row counts, and storage footprint
SELECT table_name,
       engine,
       table_rows,
       ROUND((data_length + index_length) / 1024, 2) AS total_kb
FROM information_schema.tables
WHERE table_schema = DATABASE()
ORDER BY table_name;

-- 3. Secondary index inventory
SELECT table_name, index_name, GROUP_CONCAT(column_name ORDER BY seq_in_index) AS indexed_columns, non_unique
FROM information_schema.statistics
WHERE table_schema = DATABASE()
GROUP BY table_name, index_name, non_unique
ORDER BY table_name, index_name;
