# VERDANTIA — MySQL 8 Setup, Migration & Troubleshooting Guide

Maintained by **Thavimathi JP** (`@thavimathijp12-png`).

## 1. Verify Local MySQL 8 Service (Windows 11)
- Confirm the `MySQL80` Windows service is **Running** in `services.msc` or PowerShell (`Get-Service MySQL*`).
- Confirm port `3306` is listening (`Test-NetConnection localhost -Port 3306`).

## 2. Recommended Script Execution Order
1. `database/schema/01_core_user_schema.sql`
2. `database/schema/02_world_mission_schema.sql`
3. `database/schema/03_rewards_leaderboard_schema.sql`
4. `database/migrations/003_idempotent_indexes.sql` *(safe to re-run)*
5. `database/seeds/001_worlds_and_missions.sql`
6. `database/seeds/002_missions_and_questions.sql`
7. `database/queries/verification_queries.sql`

## 3. Common Troubleshooting

| Symptom | Cause | Safe Fix |
|---|---|---|
| `ERROR 1045 (28000): Access denied` | Incorrect local MySQL password or unset `DB_PASSWORD` | Set `DB_PASSWORD` locally in your shell or `backend/.env` (never commit `.env`) |
| `ERROR 1061 (42000): Duplicate key name` | Re-running `002_indexes_and_constraints.sql` | Use `database/migrations/003_idempotent_indexes.sql` instead |
| `Table 'verdantia_db.worlds' doesn't exist` | Schema scripts not applied yet | Run `database/schema/01..03` or let Spring Boot start with `ddl-auto: update` |
| `Communications link failure` | `MySQL80` service stopped or wrong `DB_URL` port | Start `MySQL80` and verify `DB_URL` targets `localhost:3306/verdantia_db` |
