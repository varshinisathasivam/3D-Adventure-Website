# Testing Report — VERDANTIA

## Test Stack
- **Frontend Runner:** Vitest (`vitest run`) + `@testing-library/react` + `@testing-library/jest-dom` + `jsdom`
- **Backend Runner:** JUnit 5 + Spring Boot Test + MockMvc (`mvn clean test` with H2 test profile)
- **Type Checking & Bundling:** `tsc -b && vite build`
- **Linting:** ESLint (`eslint .`)

## Covered Scenarios
1. **Store & Progression (`src/test/gameStore.test.ts`)**:
   - Rejects failing mission attempts (0 XP awarded).
   - Prevents duplicate XP when replaying an already-completed mission.
   - Unlocks *First Sprout*, *Forest Guardian*, and *Identity Forged* badges.
   - Updates world restoration percentage and levels up accurately.
   - Persists avatar customization, demo auth, and graphics/reduced-motion settings.
2. **Backend API Integration (`src/test/apiIntegration.test.ts`)**:
   - Registers, hydrates session, and clears user-scoped state on logout without leaking data across accounts.
   - Clears stored JWT tokens on `401 Unauthorized` responses.
   - Surfaces `isNetworkError` on unreachable backend requests so offline demo fallback remains explicit.
3. **Local Eco-Guide (`src/test/companion.test.ts`)**:
   - Matches environmental keywords across topics (including Pollinators & Biodiversity, Green Cities & Urban Cooling, and Blue Carbon & Seagrass).
   - Returns the honest fallback response for out-of-scope queries.
4. **UI & Pages (`src/test/ui.test.tsx`)**:
   - Renders `LandingPage` with tagline and 2D WebGL fallback in jsdom.
   - Validates `AuthPage` email and password length error messages.
   - Submits questions in `CompanionPage` and renders responses.
   - Filters missions by world in `MissionCenterPage` and renders `DashboardPage`.
   - Filters badge categories in `RewardsPage` and toggles Weekly/Overall in `LeaderboardPage`.
   - Verifies `MissionModal` resets selected answers when switching between missions.
5. **Spring Boot Backend (`backend/src/test/java/com/verdantia/...`)**:
   - Auth, JWT token validation & security rules (`SecurityConfigTest`, `JwtServiceTest`, `AuthControllerTest`).
   - Entity & JPA repository mappings (`EntityAndRepositoryTests`), `LevelCalculatorTest`, `GlobalExceptionHandlerTest`.
   - Mission submission, world unlock enforcement, reward bonus XP, and badge ordering (`MissionControllerTest`, `RewardControllerTest`, `VerdantiaBackendTests`).
   - Profile, avatar, settings, leaderboard, and companion history controllers.

## Latest Verification
- `npm test` (`vitest run`): 4 test files, 19 tests passed
- `npm run lint` (`eslint .`): Passed (0 errors)
- `npm run build` (`tsc -b && vite build`): Passed
- `mvn clean test` (in `backend/`): 31 tests passed, 0 failures, 0 errors

## Known Limitations
- Interactive 3D WebGL rendering is verified in real browsers, while headless `jsdom` tests exercise the 2D WebGL fallback path.
- Backend Maven tests run against the H2 in-memory MySQL-compatible test profile; live MySQL 8 execution requires configuring `DB_PASSWORD` and `JWT_SECRET` locally.
