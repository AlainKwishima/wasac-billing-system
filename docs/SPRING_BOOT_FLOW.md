# WASAC Utility Billing System — Spring Boot Flow

## Architecture layers

```
Client (Swagger / Postman)
        │
        ▼
┌───────────────────┐
│  REST Controllers │  /api/v1/*
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│  Service layer    │  Business rules, billing engine
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│  JPA Repositories │  Spring Data JPA
└─────────┬─────────┘
          │
          ▼
┌───────────────────┐
│  PostgreSQL       │  Tables + triggers (notifications)
└───────────────────┘
```

## Authentication flow

```mermaid
flowchart TD
  Login[POST /auth/login] --> JwtService[JwtService generates token]
  JwtService --> Client[Client stores Bearer token]
  Client --> Filter[JwtAuthenticationFilter]
  Filter --> SecurityContext[SecurityContext with User principal]
  SecurityContext --> PreAuthorize[@PreAuthorize role checks]
```

## Operator billing flow

```mermaid
flowchart TD
  A[POST /customers] --> B[POST /customers/id/meters]
  B --> C[POST /meter-readings]
  C --> D{Valid reading?}
  D -->|yes| E[POST /bills/generate]
  D -->|no| X[400 validation error]
  E --> F[BillingServiceImpl calculates charges]
  F --> G[Save Bill + line items]
  G --> H[PG trigger: BILL_GENERATED notification]
```

## Payment flow

```mermaid
flowchart TD
  P[POST /bills/id/payments] --> Q[PaymentServiceImpl]
  Q --> R[Update amount_paid + outstanding_balance]
  R --> S{balance zero?}
  S -->|yes| T[status = PAID]
  S -->|no| U[status = PARTIAL]
  T --> V[PG trigger: PAYMENT_RECEIVED notification]
```

## Customer portal flow

Authenticated users with role `CUSTOMER` and a linked `customers.user_id` record can access:

- `GET /customers/me` — profile
- `GET /bills/me` — own bills
- `GET /payments/me` — own payment history

## Key components

| Package | Responsibility |
|---------|----------------|
| `controller` | REST API, Swagger tags, `@PreAuthorize` |
| `service.impl` | Billing engine, validations, role-scoped queries |
| `security` | JWT filter, `CurrentUserService`, `CurrentCustomerService` |
| `config` | `DatabaseSchemaMigration`, `DatabaseRoutineMigration` (PG triggers) |
| `util.DataSeeder` | Demo roles, tariffs, sample customer/meters/readings |

## API documentation

| Tool | URL |
|------|-----|
| **Swagger UI** | http://localhost:8080/swagger-ui/index.html |
| **Swagger UI (alt)** | http://localhost:8080/swagger-ui.html |
| **OpenAPI JSON** | http://localhost:8080/v3/api-docs |
| **Postman collection** | Import `postman/WASAC-Billing-API.postman_collection.json` |
| **Postman environment** | Import `postman/WASAC-Local.postman_environment.json` |

Authorize with `Bearer <token>` from `POST /api/v1/auth/login`.

## Seeded accounts

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@wasac.rw | admin123 |
| Operator | operator@wasac.rw | operator123 |
| Customer | customer@wasac.rw | customer123 |
