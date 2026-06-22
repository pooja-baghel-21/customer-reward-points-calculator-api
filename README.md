# Customer Rewards Program

A Spring Boot REST API that calculates retail customer reward points based on purchase transactions, broken down by month and totaled, over any date range.

## Business Rules

For each transaction:
- **2 points** for every dollar spent **over $100**
- **1 point** for every dollar spent **between $50 and $100**
- **0 points** for the portion of a purchase at or below $50

> Example: a **$120** purchase = (2 × $20) + (1 × $50) = **90 points**

Points are calculated per-transaction, then aggregated by calendar month per customer, with an overall total across the requested range.

---

## ⚠️ Build Note

This project was authored in a sandboxed environment without access to Maven Central (`repo.maven.apache.org`), so **the build could not be compiled or tested from within that environment**. The code has been carefully hand-reviewed (brace-balance checked, business logic hand-traced against all test cases, imports verified), but **you should run `mvn clean verify` yourself the first time** to confirm a clean build before relying on it. If you hit any compile error, it is most likely a minor import/annotation mismatch — open an issue or fix and PR; the architecture and logic have been thoroughly designed and self-reviewed.

---

## Tech Stack

| Component | Choice |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3.4 |
| Persistence | Spring Data JPA + H2 (in-memory) |
| API Docs | springdoc-openapi (Swagger UI) |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Mockito, AssertJ, Spring MockMvc |
| Build | Maven |

## Architecture

Layered architecture with clear separation of concerns:

```
controller/   → REST endpoints, request/response mapping, HTTP concerns only
service/      → Interfaces (abstractions) for business operations
service/impl/ → Business logic implementations
repository/   → Spring Data JPA repositories (query-level filtering)
model/        → JPA entities (Customer, Transaction)
dto/          → Request/response payloads, decoupled from entities
exception/    → Custom exceptions + centralized @RestControllerAdvice handler
util/         → RewardPointsCalculator (the core points formula, framework-free and unit-testable in isolation)
config/       → OpenAPI config, demo data seeder
```

Controllers depend only on service **interfaces**, never on implementations or repositories directly — this decouples HTTP concerns from business logic and makes the service layer swappable/mockable in tests.

---

## Project Structure

```
rewards-program/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/retailer/rewards/
    │   │   ├── RewardsProgramApplication.java
    │   │   ├── config/
    │   │   │   ├── OpenApiConfig.java
    │   │   │   └── DataSeeder.java
    │   │   ├── controller/
    │   │   │   ├── CustomerController.java
    │   │   │   ├── TransactionController.java
    │   │   │   └── RewardsController.java
    │   │   ├── dto/
    │   │   │   ├── CustomerRequest.java / CustomerResponse.java
    │   │   │   ├── TransactionRequest.java / TransactionResponse.java
    │   │   │   ├── MonthlyPoints.java
    │   │   │   └── CustomerRewardSummary.java
    │   │   ├── exception/
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── InvalidDateRangeException.java
    │   │   │   ├── ErrorResponse.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── model/
    │   │   │   ├── Customer.java
    │   │   │   └── Transaction.java
    │   │   ├── repository/
    │   │   │   ├── CustomerRepository.java
    │   │   │   └── TransactionRepository.java
    │   │   ├── service/
    │   │   │   ├── CustomerService.java / impl/CustomerServiceImpl.java
    │   │   │   ├── TransactionService.java / impl/TransactionServiceImpl.java
    │   │   │   └── RewardsService.java / impl/RewardsServiceImpl.java
    │   │   └── util/
    │   │       └── RewardPointsCalculator.java
    │   └── resources/
    │       └── application.yml
    └── test/
        ├── java/com/retailer/rewards/
        │   ├── util/RewardPointsCalculatorTest.java
        │   ├── service/CustomerServiceImplTest.java
        │   ├── service/RewardsServiceImplTest.java
        │   ├── controller/RewardsControllerTest.java
        │   ├── controller/TransactionControllerTest.java
        │   └── integration/RewardsIntegrationTest.java
        └── resources/application.yml
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Internet access to Maven Central (for first build)

### Build & Run

```bash
git clone <your-repo-url>
cd rewards-program
mvn clean install
mvn spring-boot:run
```

The app starts on **http://localhost:8080** and seeds a demo dataset on startup (see below).

### Run Tests

```bash
mvn test                 # unit + slice tests
mvn verify                # includes integration tests
```

### Swagger UI

Interactive API docs: **http://localhost:8080/swagger-ui.html**
Raw OpenAPI spec: **http://localhost:8080/v3/api-docs**

### H2 Console (inspect the in-memory DB)

**http://localhost:8080/h2-console**
JDBC URL: `jdbc:h2:mem:rewardsdb` · User: `sa` · Password: *(blank)*

---

## Demo Dataset

On startup, `DataSeeder` creates **4 customers** with transactions spread across **April–June 2026**, deliberately chosen to exercise every tier and boundary of the points formula:

| Customer | Notable transactions | Why it's interesting |
|---|---|---|
| Alice Johnson | $120.00, $45.00, $75.50, $200.00, **$100.00**, $59.99 | Hits every tier + the exact $100 boundary |
| Bob Smith | **$50.00**, $80.00, $150.75, $30.00, $99.99 | Hits the exact $50 boundary + fractional cents |
| Carla Diaz | $500.00, $65.25 | Only active in **one** month (tests partial-range customers) |
| Dev Patel | $1000.00, $250.00, $100.01 | High spender across all 3 months + a near-boundary case |

This dataset is created in-memory at every startup — no manual setup needed to explore the API.

---

## API Reference

Base URL: `http://localhost:8080/api/v1`

All endpoints return JSON. All errors return a consistent shape (see [Error Handling](#error-handling)).

### Customers

| Method | Path | Description |
|---|---|---|
| `POST` | `/customers` | Create a new customer |
| `GET` | `/customers` | List all customers |
| `GET` | `/customers/{id}` | Get a customer by numeric id |
| `GET` | `/customers/search?name={name}` | Get a customer by exact name (case-insensitive) |

**Create a customer**
```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice Johnson", "email": "alice@example.com"}'
```
```json
{ "id": 1, "name": "Alice Johnson", "email": "alice@example.com" }
```

### Transactions

| Method | Path | Description |
|---|---|---|
| `POST` | `/transactions` | Record a purchase transaction |
| `GET` | `/transactions?startDate=&endDate=` | List all transactions, optionally filtered by date range |
| `GET` | `/transactions/customer/{customerId}?startDate=&endDate=` | List transactions for one customer, optionally filtered by date range |

**Record a transaction**
```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "amount": 120.00, "transactionDate": "2026-04-15"}'
```
```json
{
  "id": 1,
  "customerId": 1,
  "customerName": "Alice Johnson",
  "amount": 120.00,
  "transactionDate": "2026-04-15",
  "pointsEarned": 90
}
```

**Date-range filtering (query-level, pushed to the database)**
```bash
curl "http://localhost:8080/api/v1/transactions/customer/1?startDate=2026-05-01&endDate=2026-05-31"
```

### Rewards (the core feature)

| Method | Path | Description |
|---|---|---|
| `GET` | `/rewards?startDate=&endDate=` | Monthly + total points for **every** customer |
| `GET` | `/rewards/customer/{customerId}?startDate=&endDate=` | Monthly + total points for one customer, **by id** |
| `GET` | `/rewards/customer?name={name}&startDate=&endDate=` | Monthly + total points for one customer, **by name** |

`startDate` / `endDate` are optional `yyyy-MM-dd` query params (inclusive). Omitting both returns points across all recorded history.

**Get rewards for a customer by id, for a specific 3-month window**
```bash
curl "http://localhost:8080/api/v1/rewards/customer/1?startDate=2026-04-01&endDate=2026-06-30"
```
```json
{
  "customerId": 1,
  "customerName": "Alice Johnson",
  "monthlyPoints": [
    { "month": "2026-04", "points": 90 },
    { "month": "2026-05", "points": 275 },
    { "month": "2026-06", "points": 9 }
  ],
  "totalPoints": 374
}
```

**Get rewards for a customer by name**
```bash
curl "http://localhost:8080/api/v1/rewards/customer?name=Alice%20Johnson"
```

**Get rewards for all customers**
```bash
curl "http://localhost:8080/api/v1/rewards"
```

---

## Error Handling

All errors are handled centrally by `GlobalExceptionHandler` and return a consistent JSON shape:

```json
{
  "timestamp": "2026-06-20T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Customer with id 99 not found",
  "path": "/api/v1/rewards/customer/99",
  "details": null
}
```

| Scenario | HTTP Status |
|---|---|
| Resource not found (customer/transaction) | `404 Not Found` |
| Duplicate customer name on create | `409 Conflict` |
| `startDate` after `endDate` | `400 Bad Request` |
| Request body validation failure (e.g. negative amount, blank name, future date) | `400 Bad Request` (with field-level `details`) |
| Malformed JSON / type mismatch in query params | `400 Bad Request` |
| Unexpected server error | `500 Internal Server Error` |

## Validation

Enforced via Jakarta Bean Validation annotations on request DTOs:
- `CustomerRequest`: name required (≤100 chars), email must be valid format if present
- `TransactionRequest`: customerId required & positive; amount required, non-negative, max 2 decimal places; transactionDate required and cannot be in the future

---

## Design Notes

- **Why `BigDecimal`** for money — avoids floating point rounding errors in financial calculations.
- **Points formula isolated in `RewardPointsCalculator`** — a pure, static utility with no Spring dependencies, so it's trivially unit-testable and the rule is in exactly one place.
- **Query-level date filtering** — `TransactionRepository` uses JPQL `BETWEEN` clauses so date filtering happens in the database, not by loading everything into memory and filtering in Java.
- **DTOs decouple the API contract from JPA entities** — entity changes don't leak into the API, and vice versa.
- **`@Transactional(readOnly = true)`** on read paths for clarity and minor performance benefit.
- **Customer lookup by id or by name** are both first-class, since the requirements call out retrieval "by customer identifiers (ID or name)."

## Testing Strategy

- **Unit tests** (`RewardPointsCalculatorTest`, `CustomerServiceImplTest`, `RewardsServiceImplTest`) — pure logic and service-layer behavior with Mockito-mocked repositories; no Spring context needed, fast.
- **Slice tests** (`@WebMvcTest` in `RewardsControllerTest`, `TransactionControllerTest`) — verify HTTP status codes, JSON shape, and validation wiring without booting the full app.
- **Integration tests** (`RewardsIntegrationTest`, `@SpringBootTest` + real H2) — exercise the full stack end-to-end: HTTP → Controller → Service → Repository → Database, including the exact $120 → 90 points example from the spec.

## License

MIT
