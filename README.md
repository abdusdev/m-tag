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

## Demo walkthrough

1. **Seller:** register a vehicle on *My vehicles*. It shows PENDING.
2. **Officer:** approve it on *Pending vehicles*.
3. **Seller:** copy the tag ID, then top up 500 on *Wallet*.
4. **Toll booth:** copy the tag ID from *My vehicles*, log out, open *Toll booth (demo)*, choose a plaza and enter the tag ID. The toll is PAID. (The booth is a roadside device, so signed-in users do not see it. A private browser window or http://localhost:3000/toll also works.)
5. **Successful transfer:** the seller requests it on *Transfers* with the buyer's CNIC, the buyer accepts, the officer approves it on *Pending transfers*.
6. **Toll booth again:** the toll now goes to the buyer's empty wallet and is UNPAID. The seller keeps their money.
7. **Rejected transfer (identity):** the buyer requests a transfer to Demo Unverified, who accepts. The identity check fails and the request is REJECTED.
8. **Rejected transfer (dues):** register a vehicle whose number ends in `-TAX`, `-CHL` or `-NOC`, have it approved, and transfer it to a verified owner. Accepting is REJECTED for unpaid tax, unpaid challans or a missing bank NOC (mocked).

## Design patterns

Diagram names refer to the Module 2 UML, iteration 3 (final).

| Pattern | Classes | UML diagram | Why |
|---------|---------|-------------|-----|
| Singleton | `AuditLogger` | Swimlane: "Save record in audit log" | One shared place records actions. Written by hand, not relying on Spring. |
| Factory | `UserFactory` creates `Owner` or `ExciseOfficer` | Class diagram: `User` hierarchy | Callers pick a role without naming a concrete class. |
| Strategy | `TollStrategy`, `CarToll`, `TruckToll`, `BusToll`, selected by `TollCalculator` | Use case: Identify Vehicle and Deduct Toll; class diagram: `Vehicle.category` | A new vehicle category needs a new strategy, not a change to the toll service. |
| Observer | `TransferPublisher`, `TransferListener`, `PartyNotifier` | Swimlane: confirmations to seller and buyer | Seller and buyer are notified without the transfer rules knowing how. |
| Adapter | `IdentityService` / `MockNadraAdapter`, `PaymentService` / `MockGatewayAdapter`, `ClearanceService` / `MockClearanceAdapter` | Use case: NADRA, Payment Gateway, Check Transfer Conditions | Outside systems sit behind our own interfaces and can be replaced. |
| State | `PlateStatus` and `ActiveState` in `Plate`; `VehicleStatus`; `TransferStatus` | State machine (plate) | Objects move only along allowed transitions. |
| Proxy | `OfficerOnlyVehicleReview`, `OfficerOnlyTransferReview` | Use case: Excise Officer actions | The role check stays in front of the business rules. |

## Differences from the Module 2 diagrams

| Difference | Reason |
|------------|--------|
| The owner submits a vehicle (PENDING) and the officer approves it | Later build decision |
| A vehicle has no plate until it is approved, and a request has no officer until then | Follows from that decision |
| `Vehicle.status`, `User.password` and `role` are added | Needed for approval and sign-in |
| `Notification` is added | Stores the observer's messages |
| `rollback()` is not a method: the database transaction undoes a failed `commit()` | The framework already guarantees it |
| Report lost or stolen plate, and look up vehicle (police), are not built | Only the four modules are in scope |
| Suspend, block and destroy exist in `Plate` but no screen triggers them | They belong to the use cases that are not built |
| Identity verification and transfer conditions use mock adapters | NADRA and the records are outside systems |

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
