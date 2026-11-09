#!/bin/bash
set -e

echo "Building spring boot application"
mvn clean package -DskipsTests

echo "Rebuilding docker container"
docker compose up -d --build --force-recreate

echo "Application is ready"
docker compose logs -f booking-app