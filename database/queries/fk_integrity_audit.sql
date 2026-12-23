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

-- 2. World, mission, badge, and reward reference integrity
SELECT 'missions' AS source_table, m.id, m.world_id AS missing_parent
FROM missions m
LEFT JOIN worlds w ON w.id = m.world_id
WHERE w.id IS NULL;

SELECT 'mission_questions' AS source_table, mq.id, mq.mission_id AS missing_parent
FROM mission_questions mq
LEFT JOIN missions m ON m.id = mq.mission_id
WHERE m.id IS NULL;

SELECT 'user_missions' AS source_table, um.id, um.mission_id AS missing_parent
FROM user_missions um
LEFT JOIN missions m ON m.id = um.mission_id
WHERE m.id IS NULL;

SELECT 'user_badges' AS source_table, ub.id, ub.badge_id AS missing_parent
FROM user_badges ub
LEFT JOIN badges b ON b.id = ub.badge_id
WHERE b.id IS NULL;

SELECT 'user_rewards' AS source_table, ur.id, ur.reward_id AS missing_parent
FROM user_rewards ur
LEFT JOIN rewards r ON r.id = ur.reward_id
WHERE r.id IS NULL;
