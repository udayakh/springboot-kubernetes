# Part 17 — Host ↔ Container Communication

This is the trickiest concept in the whole series, and Next.js SSR is exactly why. A bookmark fetch can run in **two different places**, each of which sees the API at a **different address**.

## The two execution contexts

1. **Server-side (`getServerSideProps`)** runs inside the Next.js Node process — i.e. inside the UI *container* when deployed. From there, the API is another container/service: `http://bookmarker-api:8181` (Compose) or `http://bookmarker-api-svc:8181` (Kubernetes).
2. **Client-side (browser)** runs on the user's machine. From there, the API is reachable only via a host-published port or an Ingress: `http://localhost:18181`, or `http://localhost/bookmarker-api`.

A single base URL cannot satisfy both. `bookmarker-api` does not resolve in a browser; `localhost` inside a container points at the container itself, not your machine.

## The two-config solution

[next.config.js](../../bookmarker-ui-nextjs/next.config.js) declares both:

```js
serverRuntimeConfig: {
  apiBaseUrl: process.env.SERVER_SIDE_API_BASE_URL || 'http://localhost:8080',
},
publicRuntimeConfig: {
  apiBaseUrl: process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080',
},
```

- `serverRuntimeConfig` is available **only** on the server.
- `publicRuntimeConfig` is exposed to the browser too.

Code reads the right one for its context via `getConfig()`:

```ts
const { serverRuntimeConfig } = getConfig()   // server-side data fetching
const { publicRuntimeConfig } = getConfig()   // browser-initiated requests
```

## How it's wired in Docker Compose

[docker-compose-app.yml](../../docker-compose-app.yml) sets both env vars to the right vantage points:

```yaml
environment:
  NEXT_PUBLIC_API_BASE_URL: http://localhost:18181   # browser -> host-published port
  SERVER_SIDE_API_BASE_URL: http://bookmarker-api:8181  # SSR -> container network
```

So during SSR the UI container talks to `bookmarker-api:8181` over the Compose network, while the HTML it returns tells the browser to hit `localhost:18181` for any client-side calls.

## In Kubernetes

The same split applies with cluster DNS and the Ingress:

- `SERVER_SIDE_API_BASE_URL` → `http://bookmarker-api-svc:8181` (ClusterIP service, [Part 23](Part-23-Services.md)).
- `NEXT_PUBLIC_API_BASE_URL` → `http://localhost/bookmarker-api` (via Ingress, [Part 24](Part-24-Ingress.md)).

## CORS

Browser-originated requests cross origins (UI on one port, API on another), so the backend opens CORS for `/api/**` in [WebMvcConfig.java](../../bookmarker-api/src/main/java/com/uday/bookmarker/config/WebMvcConfig.java):

```java
registry.addMapping("/api/**")
        .allowedMethods("*").allowedHeaders("*").allowedOriginPatterns("*");
```

Server-side calls don't need CORS (no browser involved) — only the client-side POST in [Part 16](Part-16-Add-Bookmark-Feature.md) does.

Next: [Part 18 — Dockerizing Next.js](Part-18-Dockerizing-NextJS.md).
