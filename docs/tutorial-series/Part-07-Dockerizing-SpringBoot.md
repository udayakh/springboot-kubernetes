# Part 07 — Dockerizing Spring Boot

We package the API as a container image. This repo ships **two** Dockerfiles plus a Buildpacks option.

## Option A — simple Dockerfile

[bookmarker-api/Dockerfile](../../bookmarker-api/Dockerfile) is the minimal approach: copy the fat JAR onto a JRE base image.

```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build it:

```bash
cd bookmarker-api
./mvnw clean package -DskipTests
docker build -t udaykumar/bookmarker-api:latest .
```

The downside: the entire app — dependencies and your code — lands in one layer. Change one line of code and Docker re-ships hundreds of MB of unchanged dependencies.

## Option B — layered Dockerfile

[Dockerfile.layered](../../bookmarker-api/Dockerfile.layered) uses Spring Boot's layered-JAR support to split dependencies (rarely change) from application classes (change often), giving far better cache reuse. It also runs as a non-root user:

```dockerfile
# Stage 1: extract layers
FROM eclipse-temurin:21-jre-alpine AS builder
WORKDIR /app
COPY target/*.jar app.jar
RUN java -Djarmode=layertools -jar app.jar extract

# Stage 2: assemble image layer by layer
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=builder /app/dependencies/ ./
COPY --from=builder /app/spring-boot-loader/ ./
COPY --from=builder /app/snapshot-dependencies/ ./
COPY --from=builder /app/application/ ./
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
```

Build it with `-f`:

```bash
docker build -f Dockerfile.layered -t udaykumar/bookmarker-api:latest .
```

Because `dependencies/` is copied before `application/`, a code-only change only invalidates the small final layer.

## Option C — Buildpacks (no Dockerfile)

The Spring Boot Maven plugin can build an optimized OCI image directly. The image name is preconfigured in [pom.xml](../../bookmarker-api/pom.xml) as `udaykumar/bookmarker-api`:

```bash
./mvnw spring-boot:build-image -DskipTests
```

This is what the CI pipeline uses ([Part 08](Part-08-CI-GitHub-Actions.md)).

## Option D — Google Jib

Jib (a Maven/Gradle plugin from Google) builds an optimized, layered image **without a Dockerfile and without a Docker daemon** — it can push straight to a registry. Add the plugin:

```xml
<plugin>
    <groupId>com.google.cloud.tools</groupId>
    <artifactId>jib-maven-plugin</artifactId>
    <version>3.4.4</version>
    <configuration>
        <from><image>eclipse-temurin:21-jre-alpine</image></from>
        <to><image>udaykumar/bookmarker-api</image></to>
        <container><ports><port>8181</port></ports></container>
    </configuration>
</plugin>
```

Then:

```bash
# build AND push to the registry (no local Docker needed)
./mvnw jib:build

# or build into the local Docker daemon (requires Docker)
./mvnw jib:dockerBuild

# override the name on the fly
./mvnw jib:build -Dimage=udaykumar/bookmarker-api-jib
```

`jib:build` pushes directly to Docker Hub (no daemon); `jib:dockerBuild` materializes the image locally. This repo ships with Buildpacks configured, but Jib is a strong alternative — pick whichever fits your pipeline.

## Run the container

```bash
docker run --rm -p 8181:8181 udaykumar/bookmarker-api:latest
```

> The Dockerfiles `EXPOSE 8080`, but the app listens on `8181` (or whatever `SERVER_PORT`/`server.port` is set to). `EXPOSE` is documentation only — the real port comes from the app config, so publish `8181`.

Next: [Part 08 — CI with GitHub Actions](Part-08-CI-GitHub-Actions.md).
