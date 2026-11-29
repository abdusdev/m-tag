# All in One Car Registration Plate

A number plate that holds only a tag ID, linked in the database to the vehicle, its owner and the owner's wallet. Covers vehicle registration, ownership transfer, and wallet and toll payment.

**Stack:** Next.js, Spring Boot 3 (Java 21), PostgreSQL, Docker Compose.

**Status:** in development. See [ARCHITECTURE.md](ARCHITECTURE.md).

## Database setup

The project uses the PostgreSQL installed on your machine.

1. Create the database once, in pgAdmin or with `CREATE DATABASE aio;`.
2. Copy `.env.example` to `.env`.
3. Put your PostgreSQL username and password in `.env`. Change the port in the URL if PostgreSQL is not on 5432.

Tables are created automatically when the backend starts.

## Run

Needs Docker Desktop and a running local PostgreSQL.

```powershell
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend: http://localhost:8080

## Demo accounts

Created automatically on first start. The password is `DEMO_PASSWORD` from `.env` (default `demo123`).

| Name | CNIC | Role |
|------|------|------|
| Demo Seller | 11111-1111111-1 | Owner |
| Demo Buyer | 22222-2222222-2 | Owner |
| Demo Unverified | 44444-4444444-4 | Owner (fails the mock identity check) |
| Demo Officer | 33333-3333333-3 | Excise officer |

## Backend checks

`./mvnw verify` (in `backend/`) runs the tests, the architecture rules, the format check (Spotless) and the lint rules (Checkstyle). It needs JDK 21, or run it inside Docker from the project folder:

```powershell
docker run --rm -v "${PWD}/backend:/app" -w /app maven:3.9-eclipse-temurin-21 ./mvnw -B verify
```

To fix formatting, replace `verify` with `spotless:apply`.
