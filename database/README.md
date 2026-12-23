# VERDANTIA Database Module

Maintained by **Thavimathi JP** (`@thavimathijp12-png`) — Database Developer.

## Structure
- `schema/01_core_user_schema.sql` — `verdantia_db` creation and core user tables (`users`, `user_profiles`, `avatars`, `user_settings`, `activity_logs`, `companion_messages`).
- `schema/02_world_mission_schema.sql` — Worlds, missions, quiz questions, mission completions, and player progress (`worlds`, `missions`, `mission_questions`, `user_missions`, `game_progress`).
- `schema/03_rewards_leaderboard_schema.sql` — Rewards, badges, user unlocks, and leaderboard rankings (`rewards`, `user_rewards`, `badges`, `user_badges`, `leaderboard`).
- `migrations/002_indexes_and_constraints.sql` — Secondary performance indexes for leaderboard, mission filtering, activity feeds, companion chat ordering, and mission history.
- `seeds/001_worlds_and_missions.sql` — Idempotent seed data for the 4 worlds, 8 badges, and 5 milestone rewards.
- `seeds/002_missions_and_questions.sql` — Idempotent seed data for all 20 missions and 27 quiz questions across all 4 worlds.
- `queries/verification_queries.sql` — Read-only validation and integrity-check queries for MySQL Workbench.

## Execution Order (MySQL Workbench or CLI)
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\schema\01_core_user_schema.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\schema\02_world_mission_schema.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\schema\03_rewards_leaderboard_schema.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\migrations\002_indexes_and_constraints.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\seeds\001_worlds_and_missions.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\seeds\002_missions_and_questions.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\queries\verification_queries.sql
```

> **Note:** Spring Boot's `DataSeeder` also seeds all 4 worlds, 20 missions + 27 questions, 8 badges, and 5 rewards automatically if the tables are empty on startup.
