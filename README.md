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
