# VERDANTIA — REST API Documentation

**Base URL (Local):** `http://localhost:8080/api`  
**Authentication:** Stateless local JWT (`Authorization: Bearer <token>`) — **no external auth services or paid API keys.**

---

## Health & Authentication

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/health` | Public | Returns `{ "status": "ok", "service": "verdantia-backend" }` |
| `POST` | `/auth/register` | Public | Creates user (`BCrypt` hash), profile, avatar, settings, progress, leaderboard row, returns JWT (`201 Created`, or `409 Conflict` on duplicate email) |
| `POST` | `/auth/login` | Public | Validates email & password, returns JWT (`200 OK`, or `401 Unauthorized`) |
| `POST` | `/auth/logout` | Public | Stateless logout confirmation (client clears token) |
| `GET` | `/auth/me` | Required | Returns authenticated user info |

## Profile, Avatar & Settings

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/profile` | Required | Get user profile (`username`, `email`, `bio`, `selectedWorld`, `avatarSaved`) |
| `PUT` | `/profile` | Required | Update `username`, `bio`, `selectedWorld` (syncs leaderboard username) |
| `GET` | `/avatar` | Required | Get saved 3D avatar config |
| `PUT` | `/avatar` | Required | Save 3D avatar, mark `avatarSaved=true`, evaluate `avatar-crafter` badge |
| `GET` | `/settings` | Required | Get `soundEnabled`, `graphicsQuality` (`low`/`medium`), `reducedMotion` |
| `PUT` | `/settings` | Required | Save user settings to MySQL |

## Worlds, Dashboard & Progress

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/worlds` | Optional | List all 4 worlds with user restoration % & unlock state |
| `GET` | `/worlds/{worldId}` | Optional | Get single world details (`404` if invalid) |
| `GET` | `/dashboard` | Required | Full dashboard hydration (`user`, `avatar`, `settings`, `xp`, `level`, `worlds`, `completedMissionIds`, `unlockedBadgeIds`, `earnedRewardIds`, `recentActivities`) |
| `GET` | `/progress` | Required | Alias of `/dashboard` |
| `POST` | `/progress/reset` | Required | Reset user XP, level, missions, badges, rewards, and activity logs |

## Missions

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/missions?worldId=&difficulty=&status=` | Optional | Filterable mission list (`all` or specific values) |
| `GET` | `/missions/{missionId}` | Optional | Single mission details + questions (`correctIndex` omitted) |
| `POST` | `/missions/{missionId}/submit` | Required | Server-side answer validation (≥60% required), awards mission XP + one-time milestone reward `xpBonus`, unlocks badges, prevents duplicate XP |

## Rewards, Badges, Leaderboard & Companion

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/rewards` | Optional | List all rewards with `earned` flag |
| `GET` | `/rewards/earned` | Required | List only earned rewards |
| `GET` | `/badges` | Optional | List all 8 badges with `unlocked` flag |
| `GET` | `/leaderboard?period=weekly\|overall` | Optional | Sorted rankings from MySQL |
| `GET` | `/companion/history` | Required | User-specific Eco-Guide chat history |
| `POST` | `/companion/history` | Required | Persist chat message (`sender`, `text`, `actionTip`) |
| `DELETE` | `/companion/history` | Required | Clear user chat history |

---

## Error Response Format
```json
{
  "timestamp": "2026-12-22T05:30:00Z",
  "status": 409,
  "message": "An account with this email already exists."
}
```
