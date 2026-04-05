# portfolio-api

Learning project to demonstrate backend fundamentals.

## Goal
Build a minimal REST API with:
- Spring Boot
- JWT Authentication
- PostgreSQL
- Docker

## Status
WIP (v0.1 target: YYYY-MM-DD)

## Why
I am rebuilding my backend fundamentals and transitioning to product-oriented development.

## Test
mvnw.cmd test

## Architecture
app: Spring Boot API
db: PostgreSQL
[Client] → [app] → [db]

## Run
docker compose up --build

## Stop
docker compose down

Remove database volume:

docker compose down -v

## API Check
Note: Use 127.0.0.1 instead of localhost due to WSL networking behavior.
Invoke-RestMethod -Method POST `
  -Uri "http://127.0.0.1:8080/auth/register" `
  -ContentType "application/json" `
  -Body '{"email":"test@example.com","password":"12345"}'

## Logs
docker compose logs -f app

## Troubleshooting
Cannot connect to API
Ensure containers are running:
docker compose ps
Use 127.0.0.1:8080 instead of localhost