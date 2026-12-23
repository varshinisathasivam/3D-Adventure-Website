# VERDANTIA — Database Documentation (`verdantia_db`)

**Database Engine:** MySQL 8 (`utf8mb4_unicode_ci`)  
**Modular Schema:**
- [01_core_user_schema.sql](../database/schema/01_core_user_schema.sql)
- [02_world_mission_schema.sql](../database/schema/02_world_mission_schema.sql)
- [03_rewards_leaderboard_schema.sql](../database/schema/03_rewards_leaderboard_schema.sql)

**Indexes & Optimization:** [002_indexes_and_constraints.sql](../database/migrations/002_indexes_and_constraints.sql)  
**Seed Data:**
- [001_worlds_and_missions.sql](../database/seeds/001_worlds_and_missions.sql) (4 worlds, 8 badges, 5 rewards)
- [002_missions_and_questions.sql](../database/seeds/002_missions_and_questions.sql) (20 missions, 27 quiz questions)

**Verification Queries:** [verification_queries.sql](../database/queries/verification_queries.sql)

## Entity-Relationship Overview

```mermaid
erDiagram
    users ||--|| user_profiles : has
    users ||--|| avatars : customizes
    users ||--|| user_settings : configures
    users ||--|| game_progress : tracks
    users ||--|| leaderboard : ranks
    users ||--o{ user_missions : completes
    users ||--o{ user_badges : unlocks
    users ||--o{ user_rewards : earns
    users ||--o{ activity_logs : records
    users ||--o{ companion_messages : chats
    worlds ||--o{ missions : contains
    missions ||--o{ mission_questions : includes
    missions ||--o{ user_missions : completed_in
    badges ||--o{ user_badges : awarded_in
    rewards ||--o{ user_rewards : granted_in
```

## Key Integrity Constraints
- `users.email` — `UNIQUE NOT NULL` (prevents duplicate accounts)
- `user_missions (user_id, mission_id)` — `UNIQUE` (prevents duplicate mission XP)
- `user_badges (user_id, badge_id)` — `UNIQUE` (prevents duplicate badge unlocks)
- `user_rewards (user_id, reward_id)` — `UNIQUE` (prevents duplicate bonus XP rewards)
- All user-owned rows use `ON DELETE CASCADE` referencing `users(id)`

## Secondary Indexes (`002_indexes_and_constraints.sql`)
- `idx_leaderboard_overall_xp` — fast overall ranking queries
- `idx_leaderboard_weekly_xp` — fast weekly ranking queries
- `idx_missions_world_difficulty` — fast filtered mission queries
- `idx_activity_user_created` — fast recent activity feed
- `idx_companion_user_created` — ordered chat history retrieval
- `idx_questions_mission_order` — ordered quiz question retrieval
- `idx_um_user_completed` — ordered user mission completion history
