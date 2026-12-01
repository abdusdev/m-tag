# All in One Car Registration Plate

A number plate that holds only a tag ID, linked in the database to the vehicle, its owner and the owner's wallet. Covers login, vehicle registration, ownership transfer, and wallet and toll payment.

**Stack:** Next.js with Mantine, Spring Boot 3 (Java 21), PostgreSQL, Docker Compose. Design details are in [ARCHITECTURE.md](ARCHITECTURE.md).

## How to run

You need Docker Desktop and a PostgreSQL installed and running on your machine.

1. Create the database once, in pgAdmin or with `CREATE DATABASE aio;`.
2. Create your settings file:

```powershell
Copy-Item .env.example .env
```

3. In `.env`, set your PostgreSQL username and password. Change the port in the URL if PostgreSQL is not on 5432.
4. Start the frontend and backend:

```powershell
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend: http://localhost:8080

Tables and demo accounts are created automatically. No vehicles are preloaded.

## Accounts

Vehicle owners create their own account on the **Sign up** page (name, CNIC and a password of at least 8 characters). Excise officer accounts cannot be signed up for.

The mock NADRA check passes every well-formed CNIC except `44444-4444444-4`.

## Demo accounts

The password is `DEMO_PASSWORD` from `.env` (default `demo123`).

| Name | CNIC | Role |
|------|------|------|
| Demo Seller | 11111-1111111-1 | Owner |
| Demo Buyer | 22222-2222222-2 | Owner |
| Demo Unverified | 44444-4444444-4 | Owner (fails the mock identity check) |
| Demo Officer | 33333-3333333-3 | Excise officer |

## Design principles

- **Layers:** controller to service to repository, enforced by ArchUnit tests.
- **Single responsibility:** officer decisions are separate from owner actions (`VehicleReview`, `TransferReview`).
- **Open/closed and dependency inversion:** services depend on interfaces such as `PaymentService` and `IdentityService`.
- **Low connascence:** statuses and categories are enums, and vehicle input is one record instead of several positional strings.
```powershell
git archive --format=zip --output=submission.zip --add-file=demo.mp4 HEAD
```
