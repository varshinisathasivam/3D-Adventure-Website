-- ============================================================================
-- VERDANTIA — Mission & Reward Transaction Consistency Checks (MySQL 8)
-- Expect 0 rows returned for every consistency check.
-- ============================================================================

USE verdantia_db;

-- 1. Verify game_progress.total_xp equals mission XP + earned reward bonus XP
SELECT gp.user_id,
       gp.total_xp,
       COALESCE(m_xp.sum_mission_xp, 0) + COALESCE(r_xp.sum_reward_xp, 0) AS expected_xp
FROM game_progress gp
LEFT JOIN (
    SELECT user_id, SUM(xp_awarded) AS sum_mission_xp
    FROM user_missions
    GROUP BY user_id
) m_xp ON m_xp.user_id = gp.user_id
LEFT JOIN (
    SELECT ur.user_id, SUM(r.xp_bonus) AS sum_reward_xp
    FROM user_rewards ur
    JOIN rewards r ON r.id = ur.reward_id
    GROUP BY ur.user_id
) r_xp ON r_xp.user_id = gp.user_id
WHERE gp.total_xp <> COALESCE(m_xp.sum_mission_xp, 0) + COALESCE(r_xp.sum_reward_xp, 0);

-- 2. Verify xp-500 badge holders have total_xp >= 500
SELECT ub.user_id, gp.total_xp
FROM user_badges ub
JOIN game_progress gp ON gp.user_id = ub.user_id
WHERE ub.badge_id = 'xp-500' AND gp.total_xp < 500;

-- 3. Verify avatar-crafter badge holders have avatar_saved = TRUE
SELECT ub.user_id, up.avatar_saved
FROM user_badges ub
JOIN user_profiles up ON up.user_id = ub.user_id
WHERE ub.badge_id = 'avatar-crafter' AND up.avatar_saved = FALSE;
