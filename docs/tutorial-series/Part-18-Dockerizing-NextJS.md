# Part 18 — Dockerizing Next.js

We containerize the frontend with a multi-stage build that produces a small production image.

## Enable standalone output

In [next.config.js](../../bookmarker-ui-nextjs/next.config.js), add `output: 'standalone'` so `next build` emits a self-contained server bundle with only the needed `node_modules`:

```js
const nextConfig = {
  output: 'standalone',
  async redirects() { /* ... */ },
  serverRuntimeConfig: { /* ... */ },
  publicRuntimeConfig: { /* ... */ },
}
```

## The Dockerfile

Create `bookmarker-ui-nextjs/Dockerfile` — referenced by the `bookmarker-ui` service in [docker-compose-app.yml](../../docker-compose-app.yml). A three-stage build keeps the final image lean and runs as a non-root user:

```dockerfile
# Stage 1: install dependencies
FROM node:20-alpine AS deps
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci

# Stage 2: build
FROM node:20-alpine AS builder
WORKDIR /app
COPY --from=deps /app/node_modules ./node_modules
COPY . .
RUN npm run build

# Stage 3: runtime
FROM node:20-alpine AS runner
WORKDIR /app
ENV NODE_ENV=production
RUN addgroup -S nodejs && adduser -S nextjs -G nodejs

COPY --from=builder /app/public ./public
COPY --from=builder /app/.next/standalone ./
COPY --from=builder /app/.next/static ./.next/static

USER nextjs
EXPOSE 3001
ENV PORT=3001
CMD ["node", "server.js"]
```

The `standalone` output ships a `server.js` entrypoint and only the runtime dependencies — much smaller than copying the full `node_modules`.

## Build & run

```bash
cd bookmarker-ui-nextjs
docker build -t udaykumar/bookmarker-ui-nextjs:latest .

docker run --rm -p 13001:3001 \
  -e NEXT_PUBLIC_API_BASE_URL=http://localhost:18181 \
  -e SERVER_SIDE_API_BASE_URL=http://host.docker.internal:18181 \
  udaykumar/bookmarker-ui-nextjs:latest
```

The two env vars set the host/container API URLs from [Part 17](Part-17-Host-Container-Communication.md). Under Docker Compose they're provided automatically; the `bookmarker-ui` service runs on host port `13001`.

## In CI

The `build-ui` job in [.github/workflows/build.yml](../../.github/workflows/build.yml) builds and pushes this image from `main`:

```yaml
docker build -t udaykumar/bookmarker-ui-nextjs:latest .
docker push udaykumar/bookmarker-ui-nextjs:latest
```

That completes the application. The remaining parts deploy it to Kubernetes.

Next: [Part 19 — Intro to Docker, Kubernetes & Kind](Part-19-Intro-Docker-Kubernetes-Kind.md).
