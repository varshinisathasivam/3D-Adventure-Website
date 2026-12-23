-- ============================================================================
-- VERDANTIA — Foreign-Key & Orphan-Record Integrity Audit (MySQL 8, Read-Only)
-- Expect 0 rows returned for every orphan check.
-- ============================================================================

USE verdantia_db;

-- 1. Core user-owned tables without a matching users.id
SELECT 'user_profiles' AS source_table, p.id, p.user_id
FROM user_profiles p
LEFT JOIN users u ON u.id = p.user_id
WHERE u.id IS NULL;

SELECT 'avatars' AS source_table, a.id, a.user_id
FROM avatars a
LEFT JOIN users u ON u.id = a.user_id
WHERE u.id IS NULL;

SELECT 'user_settings' AS source_table, s.id, s.user_id
FROM user_settings s
LEFT JOIN users u ON u.id = s.user_id
WHERE u.id IS NULL;

SELECT 'game_progress' AS source_table, g.id, g.user_id
FROM game_progress g
LEFT JOIN users u ON u.id = g.user_id
WHERE u.id IS NULL;

SELECT 'leaderboard' AS source_table, l.id, l.user_id
FROM leaderboard l
LEFT JOIN users u ON u.id = l.user_id
WHERE u.id IS NULL;

SELECT 'activity_logs' AS source_table, al.id, al.user_id
FROM activity_logs al
LEFT JOIN users u ON u.id = al.user_id
WHERE u.id IS NULL;

SELECT 'companion_messages' AS source_table, cm.id, cm.user_id
FROM companion_messages cm
LEFT JOIN users u ON u.id = cm.user_id
WHERE u.id IS NULL;
