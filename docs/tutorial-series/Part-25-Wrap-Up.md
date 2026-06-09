# Part 25 — Wrap-Up

We built **Bookmarker** end to end: a Spring Boot 4 API, a Next.js 15 frontend, PostgreSQL, full containerization, CI, and a Kubernetes deployment on Kind.

## What we covered

- **Backend** ([Parts 02–11](Part-02-Project-Setup.md)) — JPA entity & repository, DTO projections, Flyway migrations, pagination, search, create with validation, Testcontainers integration tests, Docker images, GitHub Actions CI, and Docker Compose for local dev.
- **Frontend** ([Parts 12–18](Part-12-Intro-React-NextJS.md)) — Next.js SSR, the listing page, search and add features, the host/container API-URL split, and a multi-stage Docker build.
- **Kubernetes** ([Parts 19–24](Part-19-Intro-Docker-Kubernetes-Kind.md)) — Kind cluster, Deployments, ConfigMaps & Secrets, PersistentVolumes, Services, and Ingress — plus the **Lens** GUI for inspecting it all.

## End-to-end deploy checklist

```bash
# 1. Build images
cd bookmarker-api && ./mvnw clean package -DskipTests && \
  docker build -f Dockerfile.layered -t udaykumar/bookmarker-api:latest . && cd ..
cd bookmarker-ui-nextjs && docker build -t udaykumar/bookmarker-ui-nextjs:latest . && cd ..

# 2. Create cluster + ingress
cd kind && bash create-cluster.sh && cd ..

# 3. Load images into Kind
kind load docker-image udaykumar/bookmarker-api:latest --name sb-k8s-series
kind load docker-image udaykumar/bookmarker-ui-nextjs:latest --name sb-k8s-series

# 4. Apply manifests in order
kubectl apply -f k8s/

# 5. Watch it come up
kubectl get pods -w
```

Then open **http://localhost/** for the UI and **http://localhost/bookmarker-api/swagger-ui.html** for the API docs.

## Access summary

| What | URL |
|---|---|
| UI (Ingress) | http://localhost/ |
| API (Ingress) | http://localhost/bookmarker-api/api/bookmarks |
| API (NodePort) | http://localhost:18181/api/bookmarks |
| UI (NodePort) | http://localhost:13001/bookmarks |
| Swagger | http://localhost/bookmarker-api/swagger-ui.html |

## Tear down

```bash
kubectl delete -f k8s/
cd kind && bash destroy-cluster.sh
```

## Where to go next

- **Horizontal scaling** — bump `replicas` and add a `HorizontalPodAutoscaler`.
- **Helm / Kustomize** — template the manifests for multiple environments.
- **Observability** — Prometheus + Grafana scraping the Actuator metrics endpoint.
- **Real secrets management** — replace base64 Secrets with Sealed Secrets or an external store ([Part 21](Part-21-ConfigMaps-and-Secrets.md)).
- **TLS** — terminate HTTPS at the Ingress with cert-manager.

Thanks for following along. Back to the [series index](README.md).
