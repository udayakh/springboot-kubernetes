# Bookmarker — Spring Boot + Kubernetes

A full-stack URL bookmarking application demonstrating a production-ready setup with Spring Boot 4, Next.js 15, PostgreSQL, Docker Compose, and Kubernetes (Kind).

---

## 1. Project Overview

Bookmarker lets users save, search, and browse URL bookmarks through a clean web interface. The backend is a RESTful Spring Boot 4 API (Java 21) and the frontend is a server-side-rendered Next.js 15 application. The stack is containerised with Docker and deployable on any Kubernetes cluster — local Kind clusters are fully scripted.

---

## 2. Application Features

- List all bookmarks with server-side pagination (10 per page)
- Search bookmarks by title (case-insensitive, partial match)
- Create new bookmarks via a form or the REST API
- Paginated navigation (First / Previous / Next / Last)
- OpenAPI / Swagger UI documentation
- Spring Boot Actuator health and metrics endpoints
- Flyway database migrations (separate scripts for H2 and PostgreSQL)
- Virtual threads enabled (Java 21 / Spring Boot 4)
- CORS configured for cross-origin frontend access

---

## 3. Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 (virtual threads) |
| Backend framework | Spring Boot 4.0.0-M1 |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL 16 (prod), H2 (tests) |
| Migrations | Flyway |
| API docs | SpringDoc OpenAPI 3 / Swagger UI |
| Validation | Jakarta Validation |
| Error handling | Zalando Problem Spring Web |
| Frontend | Next.js 15 + React 19 + TypeScript |
| Styling | Bootstrap 5 |
| HTTP client | Axios |
| Containerisation | Docker, Docker Compose |
| Orchestration | Kubernetes (Kind for local) |
| Ingress | Nginx Ingress Controller |
| CI/CD | GitHub Actions |
| Integration tests | Testcontainers + PostgreSQL 16 |

---

## 4. Prerequisites / Software Requirements

| Tool | Minimum Version | Notes |
|---|---|---|
| JDK | 21 | Temurin recommended |
| Apache Maven | 3.9+ | Or use the bundled `mvnw` wrapper |
| Node.js | 20 LTS | |
| npm | 10+ | Bundled with Node 20 |
| Docker | 25+ | Docker Desktop or Docker Engine |
| Docker Compose | v2 (plugin) | `docker compose` (no hyphen) |
| kubectl | 1.29+ | For Kubernetes deployment |
| Kind | 0.22+ | Local Kubernetes via Docker |
| Git | 2.40+ | |

> Spring Boot 4.0.0-M1 artifacts are served from `https://repo.spring.io/milestone`. The `pom.xml` already includes the repository declaration — no manual setup required.

---

## 5. Project Structure

```
springboot-kubernetes/
├── .github/
│   └── workflows/
│       └── build.yml                   # GitHub Actions CI/CD pipeline
│
├── bookmarker-api/                     # Spring Boot REST API
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/uday/bookmarker/
│   │   │   │   ├── BookmarkerApiApplication.java
│   │   │   │   ├── api/
│   │   │   │   │   └── BookmarkController.java
│   │   │   │   ├── config/
│   │   │   │   │   └── WebMvcConfig.java
│   │   │   │   └── domain/
│   │   │   │       ├── Bookmark.java
│   │   │   │       ├── BookmarkDto.java
│   │   │   │       ├── BookmarkRepository.java
│   │   │   │       ├── BookmarkService.java
│   │   │   │       ├── BookmarksResponse.java
│   │   │   │       └── CreateBookmarkRequest.java
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       ├── application-local.properties
│   │   │       ├── application-k8s.properties
│   │   │       └── db/migration/
│   │   │           ├── h2/
│   │   │           │   ├── V1__create_bookmarks_table.sql
│   │   │           │   └── V2__insert_sample_data.sql
│   │   │           └── postgresql/
│   │   │               ├── V1__create_bookmarks_table.sql
│   │   │               └── V2__insert_sample_data.sql
│   │   └── test/
│   │       └── java/com/uday/bookmarker/api/
│   │           └── BookmarkControllerTest.java
│   ├── Dockerfile
│   ├── Dockerfile.layered
│   └── pom.xml
│
├── bookmarker-ui-nextjs/               # Next.js 15 frontend
│   ├── components/
│   │   ├── Bookmark.tsx
│   │   ├── Bookmarks.tsx
│   │   ├── Navbar.tsx
│   │   ├── Pagination.tsx
│   │   └── SearchForm.tsx
│   ├── pages/
│   │   ├── _app.tsx
│   │   └── bookmarks/
│   │       ├── index.tsx
│   │       └── add.tsx
│   ├── services/
│   │   ├── api.ts
│   │   └── models.ts
│   ├── styles/
│   │   └── globals.css
│   ├── Dockerfile
│   ├── next.config.js
│   ├── package.json
│   └── tsconfig.json
│
├── k8s/                                # Kubernetes manifests
│   ├── 01-config.yml                   # ConfigMap + Secret
│   ├── 02-postgres-db.yml              # PV, PVC, Deployment, Service
│   ├── 03-bookmarker-api.yml           # API Deployment + NodePort Service
│   ├── 04-bookmarker-ui.yml            # UI Deployment + NodePort Service
│   └── 05-ingress.yml                  # Nginx Ingress rules
│
├── kind/                               # Kind cluster tooling
│   ├── kind-config.yml                 # Cluster definition with port mappings
│   ├── create-cluster.sh               # Bootstrap cluster + Nginx ingress
│   └── destroy-cluster.sh             # Tear down cluster
│
├── docker-compose.yml                  # Infrastructure only (PostgreSQL)
├── docker-compose-app.yml             # Full stack (API + UI + DB)
├── run.sh                              # Convenience script
└── README.md
```

---

## 6. Local Development

### Option A — API only with local PostgreSQL via Docker Compose

Start only the database:

```bash
docker compose -f docker-compose.yml up -d
```

Run the Spring Boot API with the `local` profile:

```bash
cd bookmarker-api
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The API is available at `http://localhost:8080`.

Run the Next.js UI in dev mode (ensure the API is running first):

```bash
cd bookmarker-ui-nextjs
npm install
npm run dev
```

The UI is available at `http://localhost:3000`.

### Option B — Full stack with Docker Compose

Build the API JAR first, then start all containers:

```bash
# Build the API JAR
cd bookmarker-api
./mvnw clean package -DskipTests
cd ..

# Start everything (PostgreSQL + API + UI)
docker compose -f docker-compose.yml -f docker-compose-app.yml up -d --build

# Tail logs
docker compose -f docker-compose.yml -f docker-compose-app.yml logs -f
```

Or use the convenience script:

```bash
# Start full stack
bash run.sh start

# Stop and remove containers
bash run.sh stop

# Restart
bash run.sh restart

# Start only the DB
bash run.sh start_infra
```

| Service | URL |
|---|---|
| REST API | http://localhost:18080 |
| Next.js UI | http://localhost:13000 |
| Swagger UI | http://localhost:18080/swagger-ui.html |
| Actuator health | http://localhost:18080/actuator/health |

---

## 7. Running Tests

Integration tests use Testcontainers to spin up a real PostgreSQL 16 container automatically. Docker must be running.

```bash
cd bookmarker-api

# Run all tests
./mvnw test

# Run tests with full lifecycle (compile + test + verify)
./mvnw verify
```

The `BookmarkControllerTest` covers:

- Paginated bookmark listing (page 1 and page 2)
- Title search with partial matching
- Bookmark creation (201 Created)
- Validation error on missing URL (400 Bad Request)

To run a single test class:

```bash
./mvnw test -Dtest=BookmarkControllerTest
```

---

## 8. Building Docker Images

### Standard Dockerfile

```bash
cd bookmarker-api
./mvnw clean package -DskipTests
docker build -t udaykumar/bookmarker-api:latest .
```

### Layered Dockerfile (optimised layer caching)

```bash
cd bookmarker-api
./mvnw clean package -DskipTests
docker build -f Dockerfile.layered -t udaykumar/bookmarker-api:latest .
```

### Cloud-Native Buildpacks (no Dockerfile required)

```bash
cd bookmarker-api
./mvnw spring-boot:build-image -DskipTests
```

### Next.js UI image

```bash
cd bookmarker-ui-nextjs
docker build -t udaykumar/bookmarker-ui-nextjs:latest .
```

### Push to Docker Hub

```bash
docker push udaykumar/bookmarker-api:latest
docker push udaykumar/bookmarker-ui-nextjs:latest
```

---

## 9. Kubernetes Deployment (Kind)

### Step 1 — Create the Kind cluster

The Kind cluster is configured with port mappings so services are accessible from the host:

```bash
cd kind
bash create-cluster.sh
```

This creates a cluster named `sb-k8s-series` and installs the Nginx Ingress Controller. Wait until the script reports the controller is ready.

Port mappings:

| Host port | Cluster port | Service |
|---|---|---|
| 80 | 80 | Nginx Ingress HTTP |
| 443 | 443 | Nginx Ingress HTTPS |
| 18080 | 30090 | bookmarker-api (NodePort) |
| 13000 | 30080 | bookmarker-ui (NodePort) |

### Step 2 — Load Docker images into the cluster

```bash
kind load docker-image udaykumar/bookmarker-api:latest --name sb-k8s-series
kind load docker-image udaykumar/bookmarker-ui-nextjs:latest --name sb-k8s-series
```

### Step 3 — Apply Kubernetes manifests

```bash
kubectl apply -f k8s/01-config.yml
kubectl apply -f k8s/02-postgres-db.yml
kubectl apply -f k8s/03-bookmarker-api.yml
kubectl apply -f k8s/04-bookmarker-ui.yml
kubectl apply -f k8s/05-ingress.yml
```

Or apply everything at once:

```bash
kubectl apply -f k8s/
```

### Step 4 — Verify the deployment

```bash
# Watch pods come up
kubectl get pods -w

# Check services
kubectl get svc

# Check ingress
kubectl get ingress
```

### Step 5 — Access the application

| Access method | URL |
|---|---|
| API via NodePort | http://localhost:18080/api/bookmarks |
| UI via NodePort | http://localhost:13000/bookmarks |
| API via Ingress | http://localhost/bookmarker-api/api/bookmarks |
| UI via Ingress | http://localhost/ |
| Swagger UI via Ingress | http://localhost/bookmarker-api/swagger-ui.html |

### Step 6 — Tear down

```bash
# Remove all app resources
kubectl delete -f k8s/

# Destroy the cluster entirely
cd kind
bash destroy-cluster.sh
```

### Kubernetes Secrets

The `k8s/01-config.yml` Secret contains base64-encoded credentials:

```bash
# Encode a value
echo -n "postgres" | base64   # → cG9zdGdyZXM=

# Decode a value
echo "cG9zdGdyZXM=" | base64 --decode
```

For production, use an external secrets manager (Vault, AWS Secrets Manager, Sealed Secrets, etc.).

---

## 10. API Documentation (Swagger)

When the API is running, Swagger UI is available at:

- Local (bare metal): http://localhost:8080/swagger-ui.html
- Docker Compose: http://localhost:18080/swagger-ui.html
- Kubernetes (NodePort): http://localhost:18080/swagger-ui.html
- Kubernetes (Ingress): http://localhost/bookmarker-api/swagger-ui.html

### REST Endpoints

| Method | Path | Description |
|---|---|---|
| GET | /api/bookmarks | List bookmarks (paginated) |
| GET | /api/bookmarks?query=spring | Search by title |
| GET | /api/bookmarks?page=2 | Get page 2 |
| GET | /api/bookmarks/{id} | Get a single bookmark by id (404 if not found) |
| POST | /api/bookmarks | Create bookmark |
| PUT | /api/bookmarks/{id} | Update a bookmark (404 if not found) |
| DELETE | /api/bookmarks/{id} | Delete a bookmark (204 No Content, 404 if not found) |
| GET | /actuator/health | Health check |
| GET | /actuator/metrics | Metrics |

> Not-found responses follow RFC 7807 (`application/problem+json`) via Spring's `ProblemDetail`.

### Example — Create a bookmark

```bash
curl -s -X POST http://localhost:8080/api/bookmarks \
  -H "Content-Type: application/json" \
  -d '{"title": "Uday", "url": "https://uday.in"}' | jq
```

### Example — List bookmarks

```bash
curl -s "http://localhost:8080/api/bookmarks?page=1" | jq
```

### Example — Search bookmarks

```bash
curl -s "http://localhost:8080/api/bookmarks?query=spring&page=1" | jq
```

### Example — Get a bookmark by id

```bash
curl -s http://localhost:8080/api/bookmarks/1 | jq
```

### Example — Update a bookmark

```bash
curl -s -X PUT http://localhost:8080/api/bookmarks/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "Updated Title", "url": "https://updated.example.com"}' | jq
```

### Example — Delete a bookmark

```bash
curl -i -X DELETE http://localhost:8080/api/bookmarks/1
# → HTTP/1.1 204 No Content
```

### Response shape

```json
{
  "data": [
    {
      "id": 1,
      "title": "Spring Boot Official Docs",
      "url": "https://docs.spring.io/...",
      "createdAt": "2025-01-15T10:30:00Z"
    }
  ],
  "totalElements": 12,
  "totalPages": 2,
  "currentPage": 1,
  "isFirst": true,
  "isLast": false,
  "hasNext": true,
  "hasPrevious": false
}
```

---

## 11. GitHub Actions CI/CD

The workflow at `.github/workflows/build.yml` runs on every push to every branch.

### `build-api` job

1. Checks out the code
2. Sets up JDK 21 (Temurin) with Maven cache
3. Runs `./mvnw verify` (compiles + runs all tests with Testcontainers)
4. On `main` branch only: builds the JAR and publishes the Docker image to Docker Hub via Spring Boot Buildpacks

### `build-ui` job

1. Checks out the code
2. Sets up Node.js 20 with npm cache
3. Runs `npm ci` to install dependencies
4. Runs `npm run build` to verify the TypeScript build
5. On `main` branch only: builds and pushes the Docker image to Docker Hub

### Required GitHub Secrets

Go to **Settings → Secrets and variables → Actions** and add:

| Secret name | Value |
|---|---|
| `DOCKER_USERNAME` | Your Docker Hub username |
| `DOCKER_PASSWORD` | Your Docker Hub access token |

### Triggering manually

```bash
# Push to any branch to trigger CI
git add .
git commit -m "trigger build"
git push origin feature/my-feature

# Push to main to also publish Docker images
git push origin main
```
