# portfolio-api
Learning project to demonstrate backend fundamentals.
Task management API.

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

## Set
### build
.\demo\mvnw clean package -f .\demo\pom.xml
### Run
docker compose up --build
### Operation check
curl http://127.0.0.1:8080/health
### Environment variable
- JWT_SECRET
### Stop
docker compose down
Remove database volume:
docker compose down -v

## API Endpoints
|Method|path|Description|Auth|
|------|----|-----------|----|
|POST|/auth/register|register user|No|
|POST|/auth/login|login & get JWT|No|
|GET|/health|health check|No|
|GET|/tasks|get task list|yes|
|GET|/tasks/{id}|get task|yes|
|POST|/tasks|register task|yes|
|PUT|/tasks/{id}|update task|yes|
|DELETE|/tasks/{id}|delete task|yes|
### Request sample
```json
{"email":"test@example.com", "password":"..."}
```
### Response sample
```json
{"token":"..."}
```
## Error Response

All error responses follow this format:

- timestamp: Time when the error occurred
- requestId: Unique ID for tracing logs
- status: HTTP status code
- code: Application-specific error code
- error: HTTP reason phrase
- message: Human-readable message
- path: Request path

## Error Codes

- TASK_NOT_FOUND: Task does not exist
- VALIDATION_ERROR: Request validation failed
- UNAUTHORIZED: Authentication is required

## Architecture
app: Spring Boot API
db: PostgreSQL
[Client] → [app] → [db]

## Design Notes
- Conroller：HTTP入出力を扱う
- Repository：永続化
- EntityとDTOを分離
- 認証はJWT+Filterで行い、各リクエストごとにトークンを検証

## Test
mvnw.cmd test
### Tasks
- GET /tasks が正常に一覧を返すことを確認（200）
- GET /tasks が空配列を返すことを確認（200）
- POST /tasks が正常入力で作成されることを確認（201）
- POST /tasks が不正入力（empty / blank / null）で400 を返すことを確認
- 未認証で /tasks にアクセスした場合 401 を返すことを確認
### Auth
- POST /auth/register が正常入力で 201 を返すことを確認
- POST /auth/register が不正入力で 400 を返すことを確認（バリデーション）

## API Check
Note: Use 127.0.0.1 instead of localhost due to WSL networking behavior.
Invoke-RestMethod -Method POST `
  -Uri "http://127.0.0.1:8080/auth/register" `
  -ContentType "application/json" `
  -Body '{"email":"test@example.com","password":"12345"}'
環境によっては localhost が IPv6 (::1) に解決され、接続できない場合があります。

## Logs
docker compose logs -f app

## Troubleshooting
Cannot connect to API
Ensure containers are running:
docker compose ps
Use 127.0.0.1:8080 instead of localhost