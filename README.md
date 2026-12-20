# Versions Timeline Summarizer

Monorepo powered by **pnpm** + **Turborepo** with a **Spring Boot 4** backend (`apps/api`), a **Next.js 16.5.3** frontend (`apps/ui`), and **MongoDB**.

## Structure

```text
.
├── apps/
│   ├── api/                 # Spring Boot 4 (Java 25, MongoDB, AI summarization)
│   └── ui/                  # Next.js 16.5.3 (React 19, TypeScript, Tailwind CSS)
├── docker-compose.yml       # MongoDB + API + UI containers
├── package.json             # Root Turborepo scripts
├── pnpm-workspace.yaml
└── turbo.json
```

## Quick Start

### Docker (full stack)

```bash
docker compose up --build
```

- UI: `http://localhost:3000`
- API Health: `http://localhost:8080/actuator/health`

### Local Development

```bash
pnpm dev:full
```

Starts MongoDB in Docker and launches `api` and `ui` via Turborepo.

## Common Commands

| Command | Description |
| :--- | :--- |
| `pnpm dev:full` | Start MongoDB and run `api` + `ui` |
| `pnpm build` | Build all apps |
| `pnpm lint` | Run linters, typechecks, and formatting checks |
| `pnpm format` | Auto-format all apps |
| `pnpm test` | Run tests |
| `pnpm eval` | Run live LLM evals (`apps/api`) |
| `pnpm db:up` / `db:down` / `db:reset` | Manage MongoDB container |
