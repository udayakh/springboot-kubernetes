# Bookmarker Tutorial Series

A 25-part, hands-on series that builds **Bookmarker** — a full-stack URL bookmarking application — from an empty directory to a Kubernetes deployment. The stack is Spring Boot 4 (Java 21), Next.js 15 (React 19 + TypeScript), PostgreSQL, Docker, and Kubernetes (Kind).

> These docs are written against the actual code in this repository. Each part references real files under [bookmarker-api/](../../bookmarker-api/), [bookmarker-ui-nextjs/](../../bookmarker-ui-nextjs/), [k8s/](../../k8s/), and [kind/](../../kind/).

## Series Roadmap

### Backend — Spring Boot REST API
| Part | Title |
|---|---|
| 01 | [Introduction](Part-01-Introduction.md) |
| 02 | [Project Setup](Part-02-Project-Setup.md) |
| 03 | [Get Bookmarks API](Part-03-GetBookmarks-API.md) |
| 04 | [Flyway Migrations](Part-04-Flyway-Migrations.md) |
| 05 | [DTO Projections](Part-05-DTO-Projections.md) |
| 06 | [Integration Testing with Testcontainers](Part-06-Integration-Testing-Testcontainers.md) |
| 07 | [Dockerizing Spring Boot](Part-07-Dockerizing-SpringBoot.md) |
| 08 | [CI with GitHub Actions](Part-08-CI-GitHub-Actions.md) |
| 09 | [Search Bookmarks API](Part-09-Search-Bookmarks-API.md) |
| 10 | [Create Bookmarks API](Part-10-Create-Bookmarks-API.md) |
| 11 | [Docker Compose for Local Dev](Part-11-DockerCompose-Local-Dev.md) |

### Frontend — Next.js
| Part | Title |
|---|---|
| 12 | [Intro to React & Next.js](Part-12-Intro-React-NextJS.md) |
| 13 | [Next.js Project Setup](Part-13-NextJS-Project-Setup.md) |
| 14 | [Bookmarks Listing Page](Part-14-Bookmarks-Listing-Page.md) |
| 15 | [Search Feature UI](Part-15-Search-Feature-UI.md) |
| 16 | [Add Bookmark Feature](Part-16-Add-Bookmark-Feature.md) |
| 17 | [Host ↔ Container Communication](Part-17-Host-Container-Communication.md) |
| 18 | [Dockerizing Next.js](Part-18-Dockerizing-NextJS.md) |

### Orchestration — Kubernetes
| Part | Title |
|---|---|
| 19 | [Intro to Docker, Kubernetes & Kind](Part-19-Intro-Docker-Kubernetes-Kind.md) |
| 20 | [Pods and Deployments](Part-20-Pods-and-Deployments.md) |
| 21 | [ConfigMaps and Secrets](Part-21-ConfigMaps-and-Secrets.md) |
| 22 | [Persistent Volumes](Part-22-Persistent-Volumes.md) |
| 23 | [Services](Part-23-Services.md) |
| 24 | [Ingress](Part-24-Ingress.md) |
| 25 | [Wrap-Up](Part-25-Wrap-Up.md) |

## Prerequisites

JDK 21, Maven 3.9+ (or the bundled `mvnw`), Node.js 20 LTS, Docker 25+, kubectl 1.29+, and Kind 0.22+. See the [project README](../../README.md) for the full requirements table.
