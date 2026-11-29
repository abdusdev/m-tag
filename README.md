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

## Demo accounts

The password is `DEMO_PASSWORD` from `.env` (default `demo123`).

| Name | CNIC | Role |
|------|------|------|
| Demo Seller | 11111-1111111-1 | Owner |
| Demo Buyer | 22222-2222222-2 | Owner |
| Demo Unverified | 44444-4444444-4 | Owner (fails the mock identity check) |
| Demo Officer | 33333-3333333-3 | Excise officer |

## Demo walkthrough

1. **Seller:** register a vehicle on *My vehicles*. It shows PENDING.
2. **Officer:** approve it on *Pending vehicles*.
3. **Seller:** copy the tag ID, then top up 500 on *Wallet*.
4. **Toll scan:** enter the tag ID. The toll is PAID.
5. **Successful transfer:** the seller requests it on *Transfers* with the buyer's CNIC, the buyer accepts, the officer approves it on *Pending transfers*.
6. **Toll scan again:** the toll now goes to the buyer's empty wallet and is UNPAID. The seller keeps their money.
7. **Rejected transfer (identity):** the buyer requests a transfer to Demo Unverified, who accepts. The identity check fails and the request is REJECTED.
8. **Rejected transfer (dues):** register a vehicle whose number ends in `-TAX`, `-CHL` or `-NOC`, have it approved, and transfer it to a verified owner. Accepting is REJECTED for unpaid tax, unpaid challans or a missing bank NOC (mocked).

## Design patterns

| Pattern | Classes | UML diagram | Why |
|---------|---------|-------------|-----|
| Singleton | `AuditLogger` | Class diagram | One shared place records actions. Written by hand, not relying on Spring. |
| Factory | `UserFactory` creates `Owner` or `ExciseOfficer` | Class diagram: `User` hierarchy | Callers pick a role without naming a concrete class. |
| Strategy | `TollStrategy`, `CarToll`, `TruckToll`, `BusToll`, selected by `TollCalculator` | Class diagram, toll scan flow | A new vehicle category needs a new strategy, not a change to the toll service. |
| Observer | `TransferPublisher`, `TransferListener`, `PartyNotifier` | Ownership transfer sequence diagram | Seller and buyer are notified without the transfer rules knowing how. |
| Adapter | `IdentityService` / `MockNadraAdapter`, `PaymentService` / `MockGatewayAdapter` | Ownership transfer sequence diagram, system overview | Outside systems sit behind our own interfaces and can be replaced. |
| State | `VehicleStatus`, `TransferStatus` with `canMoveTo` | State diagrams | Statuses move only in a fixed order. |
| Proxy | `OfficerOnlyVehicleReview`, `OfficerOnlyTransferReview` | Class diagram, approval flows | The role check stays in front of the business rules. |

## Design principles

- **Layers:** controller to service to repository, enforced by ArchUnit tests.
- **Single responsibility:** officer decisions are separate from owner actions (`VehicleReview`, `TransferReview`).
- **Open/closed and dependency inversion:** services depend on interfaces such as `PaymentService` and `IdentityService`.
- **Low connascence:** statuses and categories are enums, and vehicle input is one record instead of several positional strings.

## Checks

Every pull request runs these in GitHub Actions.

Backend: tests, architecture rules, format (Spotless) and lint (Checkstyle). From the project folder:

```powershell
docker run --rm -v "${PWD}/backend:/app" -w /app maven:3.9-eclipse-temurin-21 ./mvnw -B verify
```

To fix formatting, replace `verify` with `spotless:apply`.

Frontend (in `frontend/`): `npm ci`, then `npm run lint`, `npm run format:check` and `npm run build`.

## Submission zip

Save the demo recording as `demo.mp4` in the project folder, then:

```powershell
git archive --format=zip --output=submission.zip --add-file=demo.mp4 HEAD
```
