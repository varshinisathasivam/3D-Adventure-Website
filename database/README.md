# VERDANTIA Database Module

Maintained by **Thavimathi JP** (`@thavimathijp12-png`) — Database Developer.

## Structure
- `../backend/sql/schema.sql` — Full MySQL 8 base schema (`verdantia_db`, 16 tables with PK/FK/unique constraints).
- `migrations/002_indexes_and_constraints.sql` — Secondary performance indexes for leaderboard, mission filtering, activity feeds, and companion chat ordering.
- `seeds/001_worlds_and_missions.sql` — Idempotent seed data for the 4 worlds, 8 badges, and 5 milestone rewards.
- `queries/verification_queries.sql` — Read-only validation and health-check queries for MySQL Workbench.

## Execution Order (MySQL Workbench or CLI)
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < backend\sql\schema.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\migrations\002_indexes_and_constraints.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\seeds\001_worlds_and_missions.sql
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < database\queries\verification_queries.sql
```

> **Note:** Spring Boot's `DataSeeder` also seeds all 4 worlds, 20 missions + questions, 8 badges, and 5 rewards automatically if the tables are empty on startup.
