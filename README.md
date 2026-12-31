# VERDANTIA — The Living Planet

**Tagline:** *Play. Explore. Protect. Transform.*

VERDANTIA is an interactive 3D environmental adventure web application built with React, TypeScript, Three.js / React Three Fiber, Tailwind CSS, GSAP, and Zustand. Players explore four stylized low-poly worlds, complete validated environmental missions, earn XP and badges, customize their 3D avatar, and watch each ecosystem visibly recover.

> **Full-Stack Architecture:** VERDANTIA combines the React + Three.js 3D frontend with a **Java 17 + Spring Boot 3.3.5** REST API backend (`backend/`) and **MySQL 8** database (`database/`), secured with JWT authentication (`Authorization: Bearer <token>`). When the backend is unreachable, the frontend explicitly offers an offline demo mode fallback.

## Tech Stack

- **Frontend:** React 18, TypeScript, Vite, Three.js / React Three Fiber (`@react-three/fiber`) + Drei (`@react-three/drei`), Tailwind CSS, GSAP, React Router v6, Zustand, Lucide React
- **Backend:** Java 17, Spring Boot 3.3.5, Spring Data JPA, Spring Security + JWT (`jjwt`), Maven (`backend/`)
- **Database:** MySQL 8 (`database/` schemas, idempotent migrations, seed scripts, and health/integrity checks)
- **Testing:** Vitest + React Testing Library (`jsdom`) and JUnit 5 + Spring Boot Test + MockMvc (`H2` test profile)

## Setup & Installation

### 1. Database (MySQL 8)
Create `verdantia_db` and apply the schema, migrations, and seed scripts in `database/` (see [docs/DATABASE_DOCUMENTATION.md](./docs/DATABASE_DOCUMENTATION.md)).

### 2. Backend (Spring Boot)
Configure `JWT_SECRET` (at least 32 characters) and MySQL credentials via environment variables (see `backend/.env.example`), then run:

```bash
cd backend
mvn spring-boot:run
```

### 3. Frontend (Vite)
Copy `.env.example` to `.env` if needed (`VITE_API_BASE_URL=http://localhost:8080/api`), then run:

```bash
npm install
npm run dev
```

Open the local URL printed by Vite (typically `http://localhost:5173`).

## Available Scripts

| Command | Purpose |
| --- | --- |
| `npm run dev` | Start Vite development server |
| `npm run build` | Type-check (`tsc -b`) and build production bundle |
| `npm run lint` | Run ESLint across all TypeScript/TSX files |
| `npm test` | Run Vitest unit and UI test suite |
| `npm run preview` | Preview the production build locally |

## Hardware & Performance Optimization

Designed for smooth interaction on integrated graphics (tested target: Intel Core i5-8250U, 16 GB RAM, Intel UHD Graphics 620, Windows 11):
- Procedural low-poly geometries (no heavy external textures or high-poly meshes).
- Route-level and world-level lazy loading (`React.lazy` + `Suspense`) so only the active 3D world is mounted.
- Configurable **Low** and **Medium** graphics quality in Profile & Settings.
- **Reduced Motion** mode to disable floating, camera sway, and particle animations.
- Automatic **2D Graceful Fallback** when WebGL is unavailable.

## Documentation

- [PROJECT_STRUCTURE.md](./PROJECT_STRUCTURE.md)
- [FRONTEND_FEATURES.md](./FRONTEND_FEATURES.md)
- [DEVELOPMENT_GUIDE.md](./DEVELOPMENT_GUIDE.md)
- [TESTING_REPORT.md](./TESTING_REPORT.md)
- [GITHUB_WORKFLOW.md](./GITHUB_WORKFLOW.md)
