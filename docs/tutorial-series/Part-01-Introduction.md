# Part 01 — Introduction

Welcome to the **Bookmarker** tutorial series. Over 25 parts we build a complete, production-shaped application and ship it to Kubernetes.

## What we are building

Bookmarker lets users save, search, and browse URL bookmarks through a web interface. It is split into two deployable services plus a database:

- **bookmarker-api** — a Spring Boot 4 REST API (Java 21) backed by PostgreSQL.
- **bookmarker-ui-nextjs** — a server-side-rendered Next.js 15 frontend.
- **PostgreSQL** — the datastore, run in Docker locally and as a Pod in Kubernetes.

## Features

- List bookmarks with server-side pagination (10 per page)
- Case-insensitive partial-match search by title
- Create bookmarks via a form or the REST API
- OpenAPI / Swagger UI documentation
- Actuator health & metrics endpoints
- Flyway-managed database schema
- Java 21 virtual threads enabled

## Tech stack at a glance

| Layer | Technology |
|---|---|
| Backend | Spring Boot 4, Java 21, Spring Data JPA, Hibernate |
| Database | PostgreSQL 16 (prod), H2 (local quick-start) |
| Migrations | Flyway |
| API docs | SpringDoc OpenAPI / Swagger UI |
| Frontend | Next.js 15, React 19, TypeScript, Bootstrap 5, Axios |
| Containers | Docker, Docker Compose |
| Orchestration | Kubernetes via Kind, Nginx Ingress |
| CI | GitHub Actions |
| Testing | JUnit 5, MockMvc, Testcontainers |

## How the series is organized

The series moves in three arcs:

1. **Parts 02–11** build the backend API incrementally — from a bare project to a tested, containerized, Docker-Compose-runnable service.
2. **Parts 12–18** build the Next.js frontend and wire it to the API.
3. **Parts 19–25** introduce containers and Kubernetes, then deploy the whole stack to a local Kind cluster fronted by an Ingress.

## The end-state architecture

```
Browser ──▶ Nginx Ingress ──┬─▶ bookmarker-ui  (Next.js, SSR)
                            └─▶ bookmarker-api (Spring Boot) ──▶ PostgreSQL
```

Next: [Part 02 — Project Setup](Part-02-Project-Setup.md).
