# Architecture: All in One Car Registration Plate

Module 3 of SE-322 Software Design and Architecture: working modules built from the Module 1 requirements and the Module 2 UML, using design principles and design patterns.

> **Status:** implemented. See [README.md](README.md) for how to run it.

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
| 0 | Login | Owners sign up; everyone signs in as `OWNER` or `OFFICER`. Deliberately simple security. |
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
    BE -->|"JPA :5432"| DB[("PostgreSQL on the local machine")]
    BE -.->|adapter| NADRA["Mock NADRA"]
    BE -.->|adapter| PAY["Mock payment gateway"]
```

| Part | Technology | Container | Port |
|------|------------|-----------|------|
| Frontend | Next.js, Mantine, Node 20 | `frontend` | 3000 |
| Backend | Spring Boot 3, Java 21, Maven, Spring Web, Spring Data JPA | `backend` | 8080 |
| Database | PostgreSQL, installed on the local machine | none | 5432 |

The frontend and backend run in Docker and start with one `docker compose up`. The database is the PostgreSQL already installed on the machine, so it must be running first. Its data is stored by that installation, independent of the containers. The mocks are classes inside the backend, not separate services.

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
        login()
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
        activate()
        block()
    }
    class Wallet {
        walletId
        balance
        topUp()
        deduct()
    }
    class TollPlaza {
        name
        location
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
        checkConditions()
        commit()
    }

    User <|-- Owner
    User <|-- ExciseOfficer
    Owner "1" --> "1" Wallet
    Owner "1" --> "0..*" Vehicle
    Vehicle "1" --> "0..1" Plate
    Wallet "1" --> "0..*" TollTransaction
    Vehicle "0..*" --> "1" Wallet : charged to
    TollTransaction "0..*" --> "1" TollPlaza : at
    Vehicle "1" --> "0..*" TollTransaction
    TransferRequest "0..*" --> "1" Vehicle
    TransferRequest "0..*" --> "2" Owner : seller, buyer
    TransferRequest "0..*" --> "0..1" ExciseOfficer : approvedBy
```

**Rules**

- `chassisNumber` and `engineNumber` are unique and never change.
- A vehicle has at most one plate, created on approval.
- An owner has exactly one wallet.
- A vehicle is charged to one wallet. A sale moves the owner and wallet links together.
- A toll transaction belongs to the wallet that was linked at scan time, so history stays with the seller after a sale.

## 6. Main flows

### Vehicle registration

```mermaid
sequenceDiagram
    actor Owner
    actor Officer
    participant API as Backend
    Owner->>API: Submit vehicle details
    API->>API: Verify identity with NADRA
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
    API->>NADRA: Verify seller and buyer
    NADRA-->>API: Result
    API->>API: Check tax, challans and bank NOC
    Officer->>API: Approve or reject
    API->>API: On approve, change owner and wallet link in one transaction
    API-->>Seller: Notification
    API-->>Buyer: Notification
```

A failed identity or condition check rejects the request. Approval moves the vehicle to the buyer's wallet, so later tolls are billed to the buyer.

### Toll scan

```mermaid
flowchart TD
    A["Scan tag ID at a plaza"] --> B["Find plate, vehicle, wallet"]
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

**Plate**

```mermaid
stateDiagram-v2
    [*] --> Manufactured
    Manufactured --> Issued : issue to vehicle
    Issued --> Active : activate
    state Active {
        [*] --> Idle
        Idle --> TransferPending : transfer requested
        TransferPending --> Idle : approved or rejected
    }
    Active --> Suspended : unpaid dues
    Suspended --> Active : dues paid
    Active --> Blocked : lost or stolen
    Suspended --> Blocked : lost or stolen
    Active --> Destroyed : surrender
    Blocked --> Destroyed : replaced
    Destroyed --> [*]
```

**Transfer request**

```mermaid
stateDiagram-v2
    [*] --> Requested
    Requested: PENDING
    Accepted: ACCEPTED
    Approved: APPROVED
    Rejected: REJECTED
    Requested --> Accepted: buyer accepts, checks pass
    Requested --> Rejected: a check fails or officer rejects
    Accepted --> Approved: officer approves
    Accepted --> Rejected: officer rejects
```

The identity and condition checks run when the buyer accepts. A failure ends the request as `REJECTED`.

## 8. API

| Method and path | Who | Purpose |
|-----------------|-----|---------|
| `POST /auth/signup` | Anyone | Create an owner account |
| `POST /auth/login` | Anyone | Log in |
| `POST /auth/logout` | Signed-in user | End the session |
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
| `GET /toll/plazas` | Toll point, no login | List the toll plazas |
| `POST /toll/scan` | Toll point, no login | Charge a toll for a tag ID at a plaza |
| `GET /toll/history` | Owner | View toll history |

## 9. Design patterns

| Pattern | Where | Why |
|---------|-------|-----|
| Singleton | `AuditLogger`, written explicitly | One place that records actions |
| Factory | `UserFactory.create(role)` | Builds an `Owner` or `ExciseOfficer` without the caller knowing the class |
| Strategy | `TollStrategy`: `CarToll`, `TruckToll`, `BusToll` | A new toll rule needs no change to the toll service |
| Observer | `TransferPublisher`, `TransferListener`, `PartyNotifier` | Notification stays separate from transfer logic |
| Adapter | `IdentityService` / `MockNadraAdapter`, `PaymentService` / `MockGatewayAdapter`, `ClearanceService` / `MockClearanceAdapter` | Real outside systems can replace the mocks later |
| State | `PlateStatus`, `VehicleStatus` and `TransferStatus` with `canMoveTo` | Objects move only along allowed transitions |
| Proxy | `OfficerOnlyVehicleReview`, `OfficerOnlyTransferReview` | Access control stays outside business logic |

## 10. Frontend pages

All UI elements come from **Mantine**. One theme file (`frontend/src/theme.ts`) sets colors and shapes, and every page sits in a shared header and sidebar layout. Custom CSS is used only where Mantine cannot do the job.

| Page | Contents |
|------|----------|
| Login | Sign in |
| Sign up | Create an owner account |
| My vehicles | Owner: own vehicles and registration form |
| Wallet | Owner: balance, top-up and toll history |
| Transfers | Owner: request form, own requests and Accept |
| Pending vehicles | Officer: Approve / Reject |
| Pending transfers | Officer: Approve / Reject |
| Toll booth (demo) | Stands in for the plaza reader: enter a tag ID and see the result. Linked only for signed-out visitors |

## 11. Configuration

Nothing about the database is hardcoded. Values come from `.env`, and `.env.example` is committed.

| Variable | Used by | Example |
|----------|---------|---------|
| `SPRING_DATASOURCE_URL` | Backend | `jdbc:postgresql://host.docker.internal:5432/aio` |
| `SPRING_DATASOURCE_USERNAME` | Backend | set in `.env` |
| `SPRING_DATASOURCE_PASSWORD` | Backend | set in `.env` |
| `CORS_ORIGIN` | Backend | `http://localhost:3000` (default) |
| `NEXT_PUBLIC_API_URL` | Frontend | `http://localhost:8080`, reachable from the browser |

**Local database**

- Create the `aio` database once before the first run.
- From the backend container the host machine is `host.docker.internal`, not `localhost`. A backend run outside Docker uses `jdbc:postgresql://localhost:5432/aio`.
- Change the port in the URL if PostgreSQL listens elsewhere.
- Moving to a server later means changing only the datasource values.
- Tables are created automatically (`spring.jpa.hibernate.ddl-auto=update`).

## 12. Layout

```text
backend/            Spring Boot app, Dockerfile
  controller/       HTTP only
  service/          business rules
  repository/       data access
  model/            domain classes
  pattern/          design pattern classes
  config/           CORS and password encoding
frontend/           Next.js app, Dockerfile
docker-compose.yml
.env.example
README.md           how to run, pattern to class to UML mapping
ARCHITECTURE.md
```

## 13. Decisions

| Topic | Decision |
|-------|----------|
| User accounts | Owners sign up; demo owners and the officer are seeded. All are created through `UserFactory` |
| Identity check | The mock passes every well-formed CNIC except `44444-4444444-4` |
| Sign-in | A token held in backend memory; a restart signs everyone out |
| Toll amounts | Car 100, bus 250, truck 400 |
| Toll status | `PAID`, `UNPAID` |
| Plate status | The Module 2 state machine; approval issues and activates the plate |
| Toll plazas | Three are seeded |
| Transfer conditions | Mocked: registration numbers ending `-TAX`, `-CHL` or `-NOC` are blocked |
| Notifications | Saved in a `Notification` table and logged |
| Audit | `AuditLogger` writes to the application log |

The classes and relationships follow the Module 2 UML, iteration 3. Differences are listed in [README.md](README.md).
