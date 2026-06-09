# Part 11 — Docker Compose for Local Dev

Running a database by hand gets old. We use Docker Compose to manage PostgreSQL — and optionally the whole stack — with one command. There are **two** compose files that layer together.

## Profiles for different datasources

[application-local.properties](../../bookmarker-api/src/main/resources/application-local.properties) points the API at the Compose-managed PostgreSQL on host port `15432`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:15432/appdb
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.show-sql=true
```

Activate it with `-Dspring-boot.run.profiles=local`.

## Infra-only: `docker-compose.yml`

[docker-compose.yml](../../docker-compose.yml) runs just PostgreSQL, with a healthcheck so dependents can wait for readiness:

```yaml
services:
  bookmarkerdb:
    image: postgres:16-alpine
    container_name: bookmarker-db
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_DB: appdb
    ports:
      - "15432:5432"
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5
```

Workflow: start the DB, then run the API from your IDE/Maven with the `local` profile.

```bash
docker compose -f docker-compose.yml up -d
cd bookmarker-api && ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

## Full stack: `docker-compose-app.yml`

[docker-compose-app.yml](../../docker-compose-app.yml) adds the API and UI containers. The API uses `depends_on … condition: service_healthy` to wait for the DB, and connects over the Compose network using the service name `bookmarkerdb`:

```yaml
  bookmarker-api:
    build:
      context: ./bookmarker-api
      dockerfile: Dockerfile.layered
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://bookmarkerdb:5432/appdb
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
    ports: ["18181:8181"]
    depends_on:
      bookmarkerdb:
        condition: service_healthy
```

Inside the Compose network the DB is reachable as `bookmarkerdb:5432`, while from the host it's `localhost:15432` — same database, different network vantage points. The UI wiring (`NEXT_PUBLIC_API_BASE_URL` vs `SERVER_SIDE_API_BASE_URL`) is explained in [Part 17](Part-17-Host-Container-Communication.md).

## Running the full stack

Compose files **layer** — pass both with `-f`:

```bash
# build the API jar first (the layered Dockerfile copies target/*.jar)
cd bookmarker-api && ./mvnw clean package -DskipTests && cd ..

docker compose -f docker-compose.yml -f docker-compose-app.yml up -d --build
docker compose -f docker-compose.yml -f docker-compose-app.yml logs -f
```

## The convenience script

[run.sh](../../run.sh) wraps these commands:

```bash
bash run.sh start        # build jar + start full stack
bash run.sh stop         # stop & remove containers
bash run.sh restart      # stop, wait, start
bash run.sh start_infra  # DB only
```

| Service | URL |
|---|---|
| REST API | http://localhost:18181 |
| Next.js UI | http://localhost:13001 |
| Swagger UI | http://localhost:18181/swagger-ui.html |

Next: [Part 12 — Intro to React & Next.js](Part-12-Intro-React-NextJS.md).
