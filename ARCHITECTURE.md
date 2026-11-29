# Architecture: All in One Car Registration Plate

Module 3 of SE-322 Software Design and Architecture: working modules built from the Module 1 requirements and the Module 2 UML, using design principles and design patterns.

> **Status:** design only. No application code exists yet. Items marked _(proposed)_ are defaults that can still change.

## 1. Idea

The number plate holds only a **tag ID**. The database links everything else:

```mermaid
flowchart LR
    Tag["Plate (tag ID)"] --> Vehicle --> Owner --> Wallet
```

- Selling a car changes only these links in the database. The plate stays the same.
- The wallet stays with the seller.
- NADRA (identity) and the payment gateway are outside systems, mocked behind adapters.
- All other data is real data in the database. No cars are preloaded.

## 2. Scope

| # | Module | What it does |
|---|--------|--------------|
| 0 | Login | Sign in as `OWNER` or `OFFICER`. Deliberately simple security. |
| 1 | Vehicle Registration | An owner submits a vehicle, an officer approves or rejects it, approval creates a plate. |
| 2 | Ownership Transfer | A seller requests, the buyer accepts, identity is checked, an officer approves. |
| 3 | Wallet and Toll | An owner tops up a wallet, a toll scan deducts the toll by vehicle category. |

**Goal:** small and simple. The fewest classes and endpoints that work end to end.

**Out of scope:** real NADRA or payment integration, production-grade security, extra features.

## 3. System overview

```mermaid
flowchart LR
    Browser -->|"loads pages :3000"| FE["Frontend (Next.js)"]
    Browser -->|"REST / JSON :8080"| BE["Backend (Spring Boot)"]
    BE -->|JPA| DB[("PostgreSQL")]
    BE -.->|adapter| NADRA["Mock NADRA"]
    BE -.->|adapter| PAY["Mock payment gateway"]
```

| Part | Technology | Container | Port |
|------|------------|-----------|------|
| Frontend | Next.js, Node 20 | `frontend` | 3000 |
| Backend | Spring Boot 3, Java 21, Maven, Spring Web, Spring Data JPA | `backend` | 8080 |
| Database | PostgreSQL, with a data volume | `db` | 5432 inside Docker, 5433 on the host |

All three run in Docker and start with one `docker compose up`. The data stays in the volume across restarts, and `docker compose down -v` deletes it. pgAdmin can view it at `localhost:5433`. The mocks are classes inside the backend, not separate services.

## 4. Backend layers

```mermaid
flowchart TD
    C["Controller: HTTP only"] --> S["Service: business rules"]
    S --> R["Repository: data access"]
    R --> D[("Database")]
    S --> A["Adapters: IdentityService, PaymentService"]
```

- Controllers contain no business logic.
- Services depend on interfaces (`TollStrategy`, `IdentityService`, `PaymentService`), so implementations can be swapped.
- Every class comes from the Module 2 class diagram or is needed by a design pattern.

## 5. Domain model

```mermaid
classDiagram
    class User {
        name
        cnic
        password
        role
    }
    class Owner
    class ExciseOfficer
    class Vehicle {
        chassisNumber
        engineNumber
        registrationNumber
        category
        status
    }
    class Plate {
        tagId
        status
    }
    class Wallet {
        balance
        topUp()
        deduct()
    }
    class TollTransaction {
        time
        amount
        status
    }
    class TransferRequest {
        status
        seller
        buyer
        vehicle
        approvedBy
    }

    User <|-- Owner
    User <|-- ExciseOfficer
    Owner "1" --> "1" Wallet
    Owner "1" --> "0..*" Vehicle
    Vehicle "1" --> "0..1" Plate
    Wallet "1" --> "0..*" TollTransaction
    Vehicle "1" --> "0..*" TollTransaction
    TransferRequest "0..*" --> "1" Vehicle
    TransferRequest "0..*" --> "2" Owner : seller, buyer
    TransferRequest "0..*" --> "0..1" ExciseOfficer : approvedBy
```

**Rules**

- `chassisNumber` and `engineNumber` are unique and never change.
- A vehicle has at most one plate, created on approval.
- An owner has exactly one wallet.
- A toll transaction belongs to the wallet that was linked at scan time, so history stays with the seller after a sale.

## 6. Main flows

### Vehicle registration

```mermaid
sequenceDiagram
    actor Owner
    actor Officer
    participant API as Backend
    Owner->>API: Submit vehicle details
    API-->>Owner: Saved as PENDING
    Officer->>API: Approve or reject
    alt approved
        API->>API: Status APPROVED, create plate with tag ID
    else rejected
        API->>API: Status REJECTED
    end
```

### Ownership transfer

```mermaid
sequenceDiagram
    actor Seller
    actor Buyer
    actor Officer
    participant API as Backend
    participant NADRA as IdentityService
    Seller->>API: Request transfer (buyer CNIC)
    Buyer->>API: Accept
    API->>NADRA: Verify identity
    NADRA-->>API: Result
    Officer->>API: Approve or reject
    API->>API: On approve, change vehicle owner in one transaction
    API-->>Seller: Notification
    API-->>Buyer: Notification
```

The wallet is reached through the owner, so changing the vehicle's owner also moves toll billing to the buyer's wallet.

### Toll scan

```mermaid
flowchart TD
    A["Scan tag ID"] --> B["Find plate, vehicle, owner, wallet"]
    B --> C["TollStrategy by vehicle category"]
    C --> D{"Balance enough?"}
    D -->|Yes| E["Deduct and record PAID"]
    D -->|No| F["Record UNPAID"]
    E --> G["Car passes"]
    F --> G
```

## 7. Status lifecycles

**Vehicle**

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> APPROVED
    PENDING --> REJECTED
```

**Transfer request**

```mermaid
stateDiagram-v2
    [*] --> Requested
    Requested: PENDING
    Accepted: ACCEPTED
    Approved: APPROVED
    Rejected: REJECTED
    Requested --> Accepted: buyer accepts, identity verified
    Requested --> Rejected: identity check fails or officer rejects
    Accepted --> Approved: officer approves
    Accepted --> Rejected: officer rejects
```

The transfer request's `ACCEPTED` step and the handling of a failed identity check are _(proposed)_.

## 8. API

| Method and path | Who | Purpose |
|-----------------|-----|---------|
| `POST /auth/login` | Anyone | Log in |
| `POST /vehicles` | Owner | Submit a vehicle |
| `GET /vehicles/mine` | Owner | List own vehicles |
| `GET /vehicles/pending` | Officer | List pending vehicles |
| `POST /vehicles/{id}/approve` | Officer | Approve a vehicle |
| `POST /vehicles/{id}/reject` | Officer | Reject a vehicle |
| `POST /transfers` | Seller | Request a transfer |
| `GET /transfers` | Owner, Officer | List transfers |
| `POST /transfers/{id}/accept` | Buyer | Accept a transfer |
| `POST /transfers/{id}/approve` | Officer | Approve a transfer |
| `POST /transfers/{id}/reject` | Officer | Reject a transfer |
| `GET /wallet` | Owner | View the wallet |
| `POST /wallet/topup` | Owner | Add money |
| `POST /toll/scan` | Toll point _(proposed: no login)_ | Charge a toll for a tag ID |
| `GET /toll/history` | Owner | View toll history |

## 9. Design patterns

| Pattern | Where | Why |
|---------|-------|-----|
| Singleton | `AuditLogger`, written explicitly | One place that records actions |
| Factory | `UserFactory.create(role)` | Builds an `Owner` or `ExciseOfficer` without the caller knowing the class |
| Strategy | `TollStrategy`: `CarToll`, `TruckToll`, `BusToll` | A new toll rule needs no change to the toll service |
| Observer | Transfer status changes notify seller and buyer | Notification stays separate from transfer logic |
| Adapter | `IdentityService` / `MockNadraAdapter`, `PaymentService` / `MockGatewayAdapter` | Real outside systems can replace the mocks later |
| State _(optional)_ | Vehicle and transfer status checks | Statuses move only in a fixed order |
| Proxy _(optional)_ | Role check before officer actions | Access control stays outside business logic |

Optional patterns are added only if they do not add much code.

## 10. Frontend pages

| Page | Contents |
|------|----------|
| Login | Sign in |
| Owner | My vehicles, register vehicle form, wallet top-up |
| Officer | Pending vehicles and transfers with Approve / Reject |
| Transfer | Transfer request form |
| Toll scan | Enter a tag ID and see the result |

## 11. Configuration

Nothing about the database is hardcoded. Values come from `.env`, and `.env.example` is committed.

| Variable | Used by | Example |
|----------|---------|---------|
| `SPRING_DATASOURCE_URL` | Backend | `jdbc:postgresql://db:5432/aio` |
| `SPRING_DATASOURCE_USERNAME` | Backend | set in `.env` |
| `SPRING_DATASOURCE_PASSWORD` | Backend | set in `.env` |
| `CORS_ORIGIN` | Backend | `http://localhost:3000` (default) |
| `NEXT_PUBLIC_API_URL` | Frontend | `http://localhost:8080`, reachable from the browser |

**Database options**

The project uses the first row. The others stay possible because the database is never hardcoded.

| Database runs in | Backend runs in | `SPRING_DATASOURCE_URL` |
|------------------|-----------------|-------------------------|
| **Docker (default)** | **Docker** | `jdbc:postgresql://db:5432/aio` |
| Docker | Local machine | `jdbc:postgresql://localhost:5433/aio` |
| Local machine | Docker | `jdbc:postgresql://host.docker.internal:5432/aio` |
| Local machine | Local machine | `jdbc:postgresql://localhost:5432/aio` |

- The Docker database is published on host port 5433 so it does not clash with a local PostgreSQL on 5432.
- A local PostgreSQL needs the `aio` database created first. Change the port in the URL if it listens elsewhere.
- Switching databases, or moving to a server later, means changing only the datasource values.
- Tables are created automatically (`spring.jpa.hibernate.ddl-auto=update`).

## 12. Planned layout

```text
backend/            Spring Boot app, Dockerfile
frontend/           Next.js app, Dockerfile
docker-compose.yml
.env.example
README.md           how to run, pattern to class to UML mapping
ARCHITECTURE.md
```

## 13. Proposed defaults

| Topic | Default |
|-------|---------|
| User accounts | Seed demo owners and one officer through `UserFactory` (there is no register endpoint) |
| Toll amounts | Car 100, bus 250, truck 400 |
| Toll status | `PAID`, `UNPAID` |
| Plate status | `ACTIVE` |
| Notifications and audit log | Simple database tables |

The class and relationship names above follow the project brief and need to be checked against the Module 2 UML.

## 14. Build order

1. Docker Compose, backend skeleton, CORS, login
2. Vehicle registration (backend, then pages)
3. Wallet and toll
4. Ownership transfer
5. README pattern table and demo recording
