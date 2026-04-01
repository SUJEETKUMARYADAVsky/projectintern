# Finance Backend

Finance Backend is a Spring Boot API for tracking income and expenses with role-based access control.

This repository is prepared for public GitHub use:
- No real credentials are stored in source.
- Secret values use placeholders.
- Local setup stays straightforward.

## What It Supports

- JWT-based authentication (`register`, `login`)
- Role-based access:
  - `ADMIN`: manage users and records
  - `ANALYST`: read records and dashboard data
  - `VIEWER`: read dashboard data
- Financial record CRUD with filtering and pagination
- Dashboard summary, category totals, trends, and recent activity

## Tech Stack

- Java 25
- Spring Boot 3.5.13
- Spring Security + JJWT
- Spring Data JPA
- PostgreSQL (default profile)
- H2 (local profile)

## Quick Start

### 1) Copy the environment template

```powershell
Copy-Item .env.example .env
```

### 2) Set your environment variables

Use your own values in `.env` or your shell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/finance_db"
$env:DB_USERNAME="your-db-username"
$env:DB_PASSWORD="your-db-password"
$env:JWT_SECRET="your-long-random-secret-at-least-32-chars"
$env:APP_BOOTSTRAP_ENABLED="true"
$env:APP_BOOTSTRAP_ADMIN_EMAIL="your-admin-email@example.com"
$env:APP_BOOTSTRAP_ADMIN_PASSWORD="your-strong-admin-password"
```

### 3) Run the API

Local profile (H2, easiest for development):

```powershell
mvn -Dspring-boot.run.profiles=local spring-boot:run
```

Default profile (PostgreSQL):

```powershell
mvn spring-boot:run
```

Base URL:

```text
http://localhost:8080
```

## Bootstrap Admin Behavior

Bootstrap admin creation is controlled by:
- `APP_BOOTSTRAP_ENABLED`
- `APP_BOOTSTRAP_ADMIN_EMAIL`
- `APP_BOOTSTRAP_ADMIN_PASSWORD`

Behavior:
- Default profile: bootstrap disabled unless explicitly enabled.
- Local profile: bootstrap disabled unless explicitly enabled.
- If enabled and the admin email does not exist, the user is created once at startup.

## API Overview

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Users (ADMIN)

- `GET /api/users`
- `PATCH /api/users/{userId}/role`
- `PATCH /api/users/{userId}/status`

### Financial Records

- `POST /api/records` (ADMIN)
- `GET /api/records` (ADMIN, ANALYST)
- `PUT /api/records/{id}` (ADMIN)
- `DELETE /api/records/{id}` (ADMIN)

Query parameters for `GET /api/records`:
- `startDate=YYYY-MM-DD`
- `endDate=YYYY-MM-DD`
- `category=...`
- `type=INCOME|EXPENSE`
- `page`, `size`, `sortBy`, `sortDir`

### Dashboard (ADMIN, ANALYST, VIEWER)

- `GET /api/dashboard/summary`
- `GET /api/dashboard/category`
- `GET /api/dashboard/trends`
- `GET /api/dashboard/recent`

## Example Requests

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "your-admin-email@example.com",
  "password": "your-strong-admin-password"
}
```

### Auth Header

```http
Authorization: Bearer <your-jwt-token>
```

### Create Record (ADMIN)

```http
POST /api/records
Content-Type: application/json
Authorization: Bearer <your-jwt-token>

{
  "amount": 2500.75,
  "type": "INCOME",
  "category": "Consulting",
  "date": "2026-04-01",
  "description": "Q1 consulting invoice",
  "userId": 1
}
```

## Environment Variables

| Variable | Purpose | Default |
| --- | --- | --- |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/finance_db` |
| `DB_USERNAME` | Database username | placeholder in `.env.example` |
| `DB_PASSWORD` | Database password | placeholder in `.env.example` |
| `JWT_SECRET` | JWT signing secret | placeholder in config |
| `JWT_EXPIRATION_MS` | Token expiration in milliseconds | `86400000` |
| `APP_BOOTSTRAP_ENABLED` | Toggle startup admin creation | `false` |
| `APP_BOOTSTRAP_ADMIN_EMAIL` | Initial admin email | empty in default profile |
| `APP_BOOTSTRAP_ADMIN_PASSWORD` | Initial admin password | empty in default profile |

## GitHub and Privacy Checklist

- Never commit `.env` files.
- Rotate secrets before sharing environments.
- Avoid demo passwords in deployed environments.
- Set `APP_BOOTSTRAP_ENABLED=false` after initial setup in shared environments.
- Use least-privilege database credentials.

## Run with Docker

```powershell
docker build -t finance-backend:1.0.0 .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:postgresql://host.docker.internal:5432/finance_db" \
  -e DB_USERNAME="your-db-username" \
  -e DB_PASSWORD="your-db-password" \
  -e JWT_SECRET="your-long-random-secret-at-least-32-chars" \
  -e APP_BOOTSTRAP_ENABLED="true" \
  -e APP_BOOTSTRAP_ADMIN_EMAIL="your-admin-email@example.com" \
  -e APP_BOOTSTRAP_ADMIN_PASSWORD="your-strong-admin-password" \
  finance-backend:1.0.0
```

## Project Layout

```text
src/main/java/com/finance/backend/
  controller/   REST endpoints
  service/      business logic
  repository/   data access
  entity/       JPA entities
  dto/          request/response models
  security/     JWT and security config
  config/       startup bootstrap
  exception/    global error handling
  util/         mappers and helpers
```

## Production Notes

- Replace `ddl-auto: update` with schema migrations.
- Store secrets in a secret manager.
- Apply CORS and network restrictions based on deployment architecture.
