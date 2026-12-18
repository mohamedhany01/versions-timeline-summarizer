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
1. Start MongoDB only:
   ```bash
   docker compose up -d mongo
   ```
2. Run the API via Turborepo:
   ```bash
   pnpm dev
   ```
   Or build/test across the monorepo:
   ```bash
   pnpm build
   pnpm test
   ```

## Opening in IntelliJ IDEA

1. Open the monorepo root (or `apps/api` directly) in IntelliJ IDEA.
2. If opening the root, right-click `apps/api/pom.xml` → **Add as Maven Project**.
3. Ensure **Project SDK** is set to **Java 25**.
4. Enable **Settings → Build, Execution, Deployment → Compiler → Annotation Processors → Enable annotation processing** (for Lombok).
5. Run `ApiApplication` directly from the IDE!
