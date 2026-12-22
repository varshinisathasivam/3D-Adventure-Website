# VERDANTIA — Team Contribution & GitHub Collaboration Guide

**Repository:** `https://github.com/varshinisathasivam/3D-Adventure-Website`

> **GitHub Integrity Policy:** Every commit and Pull Request must be authored and submitted by the respective team member using their own GitHub account. Never impersonate collaborators, forge commit authors, or create empty/artificial PRs just to hit a number.

---

## Team Roles & Realistic PR Targets

| Member | GitHub | Role | Realistic Genuine PR Target |
| --- | --- | --- | --- |
| **Varshini Sathasivam** | `@varshinisathasivam` | Frontend Developer | **Completed** (`20` merged frontend PRs `#1`–`#20` + frontend audit) |
| **Kirubhashree S** | `@kirubhashree06` | Backend Developer | **10–14 genuine PRs** *(rather than 25 artificial splits — one PR per cohesive backend module keeps reviews meaningful)* |
| **Thavimathi JP** | `@thavimathijp12-png` | Database Developer | **6–9 genuine PRs** *(rather than 20 artificial splits — schema, indexes, seeds, validation queries, and backup/audit scripts each deserve a real PR)* |

---

## Recommended Feature Branches — Kirubhashree S (`@kirubhashree06`, Backend)
1. `backend/01-project-setup` — Spring Boot `pom.xml`, `application.yml`, `.env.example`
2. `backend/02-security-jwt` — `SecurityConfig`, `CorsConfig`, `JwtService`, `JwtAuthenticationFilter`
3. `backend/03-auth-api` — `AuthController`, `AuthService`, BCrypt hashing, duplicate email `409`
4. `backend/04-profile-avatar-settings` — `ProfileController`, `AvatarController`, `SettingsController`, `ProfileService`
5. `backend/05-worlds-api` — `WorldController`, `WorldService`
6. `backend/06-missions-validation` — `MissionController`, `MissionService`, server-side scoring & duplicate XP guard
7. `backend/07-rewards-badges` — `RewardController`, `RewardService`, bonus XP awarding
8. `backend/08-leaderboard-dashboard` — `LeaderboardController`, `DashboardController`, `LevelCalculator`
9. `backend/09-companion-history` — `CompanionController`, `CompanionService`
10. `backend/10-exception-handling` — `ApiException`, `GlobalExceptionHandler`
11. `backend/11-integration-tests` — `VerdantiaBackendTests`, `application-test.yml`
12. `backend/12-api-documentation` — `docs/API_DOCUMENTATION.md` & OpenAPI/Swagger notes

## Recommended Feature Branches — Thavimathi JP (`@thavimathijp12-png`, Database)
1. `db/01-core-schema` — `backend/sql/schema.sql` (`users`, `user_profiles`, `avatars`, `user_settings`, `game_progress`)
2. `db/02-game-tables` — `worlds`, `missions`, `mission_questions`, `user_missions`
3. `db/03-rewards-leaderboard` — `badges`, `user_badges`, `rewards`, `user_rewards`, `leaderboard`
4. `db/04-activity-companion` — `activity_logs`, `companion_messages`
5. `db/05-indexes-optimization` — `database/migrations/002_indexes_and_constraints.sql`
6. `db/06-seed-data` — `database/seeds/001_worlds_and_missions.sql`
7. `db/07-verification-queries` — `database/queries/verification_queries.sql`
8. `db/08-database-docs` — `docs/DATABASE_DOCUMENTATION.md` & `database/README.md`

---

## Step-by-Step Workflow for Each Team Member

Each collaborator runs this **from their own computer and GitHub account**:

```powershell
# 1. Clone the repository
git clone https://github.com/varshinisathasivam/3D-Adventure-Website.git
cd 3D-Adventure-Website

# 2. Verify YOUR own Git identity (never use another member's email/name)
git config user.name "Your Name"
git config user.email "your-github-email@example.com"

# 3. Sync main and create a feature branch
git checkout main
git pull origin main
git checkout -b backend/01-project-setup   # or db/01-core-schema

# 4. Make real changes, verify tests/SQL, stage, and commit
npm test                                    # frontend check (when touching integration)
mvn clean test                              # inside backend/ (for backend PRs)
git add <your-changed-files>
git commit -m "feat(backend): configure Spring Boot security and JWT auth"

# 5. Push your branch and open a Pull Request on GitHub
git push -u origin backend/01-project-setup
# Then open a PR against `main` on GitHub and request review from @varshinisathasivam
```

## PR Review Checklist (Copy into Every PR Description)
- [ ] Changes stay within assigned module scope (no unintended UI/design changes)
- [ ] No passwords, JWT secrets, or API keys committed
- [ ] Backend: `mvn clean test` passes (if touching `backend/`)
- [ ] Frontend: `npm run build`, `npm run lint`, and `npm test` pass (if touching `src/`)
- [ ] Database: SQL scripts are idempotent (`IF NOT EXISTS` / `INSERT IGNORE`) and verified in MySQL Workbench
