# ---- Dependencies & Build Stage ----
FROM node:24-alpine AS builder
WORKDIR /app

RUN corepack enable

# Copy workspace manifests first for dependency layer caching
COPY package.json pnpm-lock.yaml pnpm-workspace.yaml ./
COPY apps/ui/package.json ./apps/ui/package.json
RUN pnpm install --frozen-lockfile --filter @timeline/ui...

# Copy UI source and build standalone bundle
COPY apps/ui/ ./apps/ui/
ENV NEXT_TELEMETRY_DISABLED=1
RUN pnpm --filter @timeline/ui build

# ---- Runtime Stage ----
FROM node:24-alpine AS runner
WORKDIR /app

ENV NODE_ENV=production
ENV NEXT_TELEMETRY_DISABLED=1
ENV PORT=3000
ENV HOSTNAME="0.0.0.0"

RUN addgroup --system --gid 1001 nodejs && \
    adduser --system --uid 1001 nextjs

COPY --from=builder --chown=nextjs:nodejs /app/apps/ui/.next/standalone ./
COPY --from=builder --chown=nextjs:nodejs /app/apps/ui/.next/static ./apps/ui/.next/static

USER nextjs

EXPOSE 3000
CMD ["node", "apps/ui/server.js"]
