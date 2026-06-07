# WASAC Utility Billing System — Entity Relationship Diagram

## Overview

PostgreSQL relational schema for customer management, meter readings, versioned tariffs, billing, and payments.

```mermaid
erDiagram
  Role ||--o{ User : has
  User |o--o| Customer : portal_account
  Customer ||--o{ Meter : owns
  Meter ||--o{ MeterReading : has
  Customer ||--o{ Bill : receives
  Meter ||--o{ Bill : billed_on
  Bill ||--o{ BillLineItem : contains
  Bill ||--o{ Payment : paid_by
  TariffPlan ||--o{ TariffTier : tier_based
  TariffPlan ||--o{ Bill : applied_version
  User ||--o{ Notification : receives

  Customer {
    bigint id PK
    varchar full_name
    varchar national_id UK
    varchar email
    varchar phone
    varchar address
    enum status
    bigint user_id FK
  }

  Meter {
    bigint id PK
    varchar meter_number UK
    enum meter_type
    date installation_date
    enum status
    bigint customer_id FK
  }

  MeterReading {
    bigint id PK
    bigint meter_id FK
    decimal previous_reading
    decimal current_reading
    date reading_date
    int billing_month
    int billing_year
    bigint captured_by FK
  }

  TariffPlan {
    bigint id PK
    varchar name
    enum utility_type
    enum pricing_model
    decimal flat_rate
    date effective_from
    date effective_to
    int version
    boolean active
  }

  Bill {
    bigint id PK
    bigint customer_id FK
    bigint meter_id FK
    int billing_month
    int billing_year
    decimal consumption
    decimal total_amount
    decimal outstanding_balance
    enum status
    bigint tariff_plan_id FK
    date due_date
  }

  Payment {
    bigint id PK
    bigint bill_id FK
    decimal amount
    timestamp payment_date
    varchar payment_method
    bigint recorded_by FK
  }
```

## Tables

| Table | Purpose | Key constraints |
|-------|---------|-----------------|
| `roles` | ADMIN, OPERATOR, CUSTOMER | `name` unique |
| `users` | JWT system accounts | `email` unique |
| `customers` | Utility customers | `national_id` unique; optional `user_id` for portal |
| `meters` | Water/electricity meters | `meter_number` unique |
| `meter_readings` | Monthly consumption capture | unique `(meter_id, billing_year, billing_month)` |
| `tariff_plans` | Versioned tariff definitions | immutable versions; `effective_from` / `effective_to` |
| `tariff_tiers` | Tier bands for tiered pricing | linked to `tariff_plans` |
| `service_charge_configs` | Fixed monthly charges | versioned per utility type |
| `tax_configs` | VAT / tax rates | versioned |
| `penalty_configs` | Late payment penalties | versioned |
| `bills` | Generated monthly bills | unique `(meter_id, billing_year, billing_month)` |
| `bill_line_items` | Bill breakdown lines | FK to `bills` |
| `payments` | Partial/full payments | FK to `bills` |
| `notifications` | In-app customer messages | FK to `users`; DB triggers on bill events |

## Business rules (enforced in services)

- Duplicate customer registration blocked by unique `national_id`
- Inactive customers cannot receive bills
- Meter must be active to capture readings or generate bills
- `current_reading` must exceed `previous_reading`
- One reading per meter per calendar month/year
- Tariff changes apply only to future billing periods (versioning)
