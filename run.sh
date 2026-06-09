#!/usr/bin/env bash
set -euo pipefail

INFRA_COMPOSE_FILE="docker-compose.yml"
APP_COMPOSE_FILE="docker-compose-app.yml"

build_api() {
    echo "Building Spring Boot API..."
    cd bookmarker-api && ./mvnw clean package -DskipTests && cd ..
}

start_infra() {
    echo "Starting infrastructure containers..."
    docker compose -f "$INFRA_COMPOSE_FILE" up -d
    docker compose -f "$INFRA_COMPOSE_FILE" logs -f
}

stop_infra() {
    echo "Stopping infrastructure containers..."
    docker compose -f "$INFRA_COMPOSE_FILE" stop
    docker compose -f "$INFRA_COMPOSE_FILE" rm -f
}

start() {
    build_api
    docker compose -f "$INFRA_COMPOSE_FILE" -f "$APP_COMPOSE_FILE" up -d --build
    docker compose -f "$INFRA_COMPOSE_FILE" -f "$APP_COMPOSE_FILE" logs -f
}

stop() {
    docker compose -f "$INFRA_COMPOSE_FILE" -f "$APP_COMPOSE_FILE" stop
    docker compose -f "$INFRA_COMPOSE_FILE" -f "$APP_COMPOSE_FILE" rm -f
}

restart() {
    stop
    sleep 3
    start
}

ACTION="${1:-start}"
"$ACTION"
