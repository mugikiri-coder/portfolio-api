# portfolio-api
Learning project to demonstrate backend fundamentals.  
Task management API.

## ゴール
Build a minimal REST API with:
- Spring Boot
- JWT Authentication
- PostgreSQL
- Docker

## 目的
I am rebuilding my backend fundamentals and transitioning to product-oriented development.

## ステータス
WIP

---

# セットアップ

## build
```powershell
.\demo\mvnw clean package -f .\demo\pom.xml
```

## Run
```powershell
docker compose up --build
```

## Operation check
```powershell
curl http://127.0.0.1:8080/health
```

## Environment variable
- JWT_SECRET

## Stop
```powershell
docker compose down
```

Remove database volume:
```powershell
docker compose down -v
```

---

# アーキテクチャ

## 構成図
```text
Client
↓ Http Request
JwtAuthenticationFilter
↓
Controller
↓
Repository
↓
Database
```

## アーキテクチャ
```text
app: Spring Boot API
db: PostgreSQL
[Client] → [Spring Boot App] → [PostgreSQL]
```

## 設計
- Controller：HTTP入出力を扱う
- Repository：永続化
- EntityとDTOを分離
- 認証はJWT+Filterで行い、各リクエストごとにトークンを検証

## セキュリティ
- JwtAuthenticationFilter：JWTを検証
- SecurityContextHolder：認証済みユーザー情報を保持

## ER図

```text
users
- id
- email
- password_hash
```

```text
tasks
- id
- title
- done
- created_at
```

---

# API

## APIエンドポイント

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

## リクエストサンプル
```json
{"email":"test@example.com", "password":"..."}
```

## レスポンスサンプル
```json
{"token":"..."}
```

---

# API実行例

## 1. login

```powershell
Invoke-RestMethod -Method POST `
  -Uri "http://127.0.0.1:8080/auth/login" `
  -ContentType "application/json" `
  -Body '{"email":"test@example.com","password":"12345"}'
```

### 目的
ログイン認証を行い、JWTトークンを取得する。

### 期待するレスポンス
認証に成功すると、後続APIで利用するJWTトークンが返却される。

### 確認ポイント
- `/auth/login` は認証前に実行できる
- レスポンスからJWTトークンを取得できる
- 取得したJWTトークンを、後続の認証付きAPIで利用する

---

## 2. POST /tasks

```powershell
$token = "eyJhbGciOiJIUzI1Ni..."

Invoke-RestMethod -Method POST `
  -Uri "http://127.0.0.1:8080/tasks" `
  -ContentType "application/json" `
  -Body '{"title":"xxx"}' `
  -Headers @{Authorization="Bearer $token"}
```

### 目的
JWTトークンを利用して認証付きAPIを実行し、Taskを登録する。

### 期待するレスポンス
Taskの登録に成功し、登録されたTask情報が返却される

### 確認ポイント
- `Authorization` ヘッダーに `Bearer <token>` を設定している
- 認証済みユーザーのみTask登録APIを実行できる
- リクエストBodyのJSONからTaskが作成される

---

## 3. GET /tasks

```powershell
$token = "eyJhbGciOiJIUzI1Ni..."

Invoke-RestMethod -Method GET `
  -Uri "http://127.0.0.1:8080/tasks" `
  -Headers @{Authorization="Bearer $token"}
```

### 目的
JWTトークンを利用して認証付きAPIを実行し、登録済みTask一覧を取得する。

### 期待するレスポンス
登録済みTaskの一覧が返却される。

### 確認ポイント
- `Authorization` ヘッダーに `Bearer <token>` を設定している
- 認証済みユーザーのみTask一覧取得APIを実行できる
- 登録済みTaskが一覧形式で取得できる

---

# エラーハンドリング

## エラーレスポンス

All error responses follow this format:

- timestamp: Time when the error occurred
- requestId: Unique ID for tracing logs
- status: HTTP status code
- code: Application-specific error code
- error: HTTP reason phrase
- message: Human-readable message
- path: Request path

## エラーコード

- TASK_NOT_FOUND: Task does not exist
- VALIDATION_ERROR: Request validation failed
- UNAUTHORIZED: Authentication is required

---

# テスト

## 実行方法

```powershell
mvnw.cmd test
```

## Tasks
- GET /tasks が正常に一覧を返すことを確認（200）
- GET /tasks が空配列を返すことを確認（200）
- POST /tasks が正常入力で作成されることを確認（201）
- POST /tasks が不正入力（empty / blank / null）で400 を返すことを確認
- 未認証で /tasks にアクセスした場合 401 を返すことを確認

## Auth
- POST /auth/register が正常入力で 201 を返すことを確認
- POST /auth/register が不正入力で 400 を返すことを確認（バリデーション）

---

# ログ

```powershell
docker compose logs -f app
```

---

# トラブルシューティング

## Cannot connect to API

Ensure containers are running:

```powershell
docker compose ps
```

Note: Use 127.0.0.1 instead of localhost due to WSL networking behavior.

```powershell
Invoke-RestMethod -Method POST `
  -Uri "http://127.0.0.1:8080/auth/register" `
  -ContentType "application/json" `
  -Body '{"email":"test@example.com","password":"12345"}'
```

環境によっては localhost が IPv6 (::1) に解決され、接続できない場合があります。

---

# 学習メモ

## 実装して学んだこと
- Spring Bootを利用したREST APIの設計・実装
- DTOを利用したEntityとAPI入出力の分離
- 認証処理におけるService層の導入
- Docker、PostgreSQL、Flywayによる環境構築
- Spring Securityを利用し、JWT検証とSecurityContextHolderへの認証情報設定
- MockMvcを利用した認証あり／なし両方のテスト
- requestIdを利用したログ設計

## 苦労した点
- PowerShellとcurlの違いにより、HTTPリクエスト実行に手間取った
- localhostがIPv6解決され、HTTPリクエスト実行がエラーとなる問題が発生した
- Spring Security FilterChainによる認証処理の流れの理解

## 改善点
- JWTシークレットの環境変数化（ハードコーディング解消）
- /tasks におけるService層の導入
- TaskとUserの紐づけ、およびユーザー単位でのTask管理
- CI/CDによる自動テスト導入
- Testcontainersを利用し、実際のPostgreSQLに近い環境でのRepository/API統合テスト
- OpenAPI情報の整理（リクエスト／レスポンス例、エラーレスポンス、認証要件、ステータスコード等）
- HTTPS対応