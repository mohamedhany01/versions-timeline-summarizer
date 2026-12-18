# Versions Timeline Summarizer

Monorepo powered by **pnpm** + **Turborepo** (`turbo@2.11.17`), starting with the **Spring Boot 4.2.1** backend (`apps/api`) on **Java 25** with **Spring Data MongoDB**, **Actuator**, **Lombok**, and **Docker**.

## Structure

```text
.
├── apps/
│   └── api/                 # Spring Boot 4.x + Maven + Java 25
├── docker-compose.yml       # MongoDB + API containers
├── package.json             # Root Turborepo scripts
├── pnpm-workspace.yaml
└── turbo.json
```

## Quick Start

### Option 1: Run everything with Docker
```bash
docker compose up --build
```
- Hello World: `http://localhost:8080/api/hello`
- Actuator Health (includes MongoDB status): `http://localhost:8080/actuator/health`

### Option 2: Run MongoDB in Docker + API locally (or from IntelliJ IDEA)
1. Start MongoDB + API in one command:
   ```bash
   pnpm dev:full
   ```
   Or start them separately (`pnpm db:up`, then `pnpm dev`).
   Mongock automatically runs database migrations (`001-create-indexes`) and initial seed data (`002-seed-initial-data`) on startup.

2. Build, lint, or test across the monorepo:
   ```bash
   pnpm build
   pnpm lint
   pnpm test
   ```

## Database Lifecycle & Migrations (Mongock)

| Command | Description |
| :--- | :--- |
| `pnpm db:up` | Start MongoDB container (`timeline-mongo`) in background |
| `pnpm db:down` | Stop MongoDB container (preserves data) |
| `pnpm db:reset` | Wipe MongoDB volume and restart fresh (re-runs all Mongock migrations & seeds on next API start) |
| `pnpm db:shell` | Open `mongosh` connected to the `timeline` database |
| `pnpm db:logs` | Follow MongoDB container logs |
| `pnpm dev:full` | Start MongoDB and launch the API |

- **MongoDB Compass URI:** `mongodb://localhost:27017/timeline`
- **Migrations location:** `apps/api/src/main/java/com/timeline/api/migration/` (executed in `order` and tracked in `mongockChangeLog`).

## Opening in IntelliJ IDEA

1. Open the monorepo root (or `apps/api` directly) in IntelliJ IDEA.
2. If opening the root, right-click `apps/api/pom.xml` → **Add as Maven Project**.
3. Ensure **Project SDK** is set to **Java 25**.
4. Enable **Settings → Build, Execution, Deployment → Compiler → Annotation Processors → Enable annotation processing** (for Lombok).
5. Run `ApiApplication` directly from the IDE!
