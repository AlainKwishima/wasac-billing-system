# Project Health Report

**Project:** Institution Management System (IMS) — Spring Boot + React/Vite  
**Review date:** 2026-06-04  
**Location:** `c:\Users\myves\Documents\NE_Templates\Final_java_template`

## Executive summary

The project **compiles and builds** on both backend and frontend. **All 3 unit tests pass** after adding an in-memory H2 configuration for tests. **ESLint and production frontend build pass.** Runtime with the default PostgreSQL configuration fails when credentials are wrong; a new **`local` profile** allows H2 in-memory startup for development without PostgreSQL.

---

## Issues found and fixes applied

### Build

| Issue | Fix |
|-------|-----|
| Frontend `tsc` failed on `Departments.tsx` (`useForm` / `SubmitHandler` type mismatch) | Added typed `useForm<DepartmentForm>()` (and same pattern for Resources, Transactions) |
| Backend `mvn compile` | Already succeeded; no code changes required |

### Tests

| Issue | Fix |
|-------|-----|
| `IMSApplicationTests.contextLoads` failed: PostgreSQL password authentication for user `postgres` | Added `src/test/resources/application.properties` with H2 in-memory DB; added `h2` Maven dependency |

### Integration

| Issue | Fix |
|-------|-----|
| `createResource` sent `{ department: { id } }` but API expects `departmentId` | Updated `Resources.tsx` payload to `{ name, code, description, status, departmentId }` |
| Frontend API base `http://localhost:8080/api/v1` vs backend `@RequestMapping("/api/v1/...")` | Already aligned |
| CORS allows `http://localhost:5173` and `http://localhost:3000` | No change needed (Vite default is 5173) |

### Lint / code quality

| Issue | Fix |
|-------|-----|
| `@typescript-eslint/no-explicit-any` in `services.ts` | Introduced typed payloads (`LoginPayload`, `RegisterPayload`, etc.) |
| `react-hooks/set-state-in-effect` on data-fetch `useEffect` | Inlined async loaders inside `useEffect` (Departments, Resources, Transactions) |
| `react-hooks/set-state-in-effect` in `AuthContext` | Replaced effect with `useState` lazy initializer reading `localStorage` |
| `react-refresh/only-export-components` | Moved status helpers to `lib/statusUtils.ts`; split auth into `auth-context.ts`, `AuthProvider.tsx`, `useAuth.ts`; removed `cn` re-export from `Button.tsx` |

### Runtime / config

| Issue | Fix |
|-------|-----|
| `mvn spring-boot:run` fails with default `application.properties` when PostgreSQL password is not `changeme` | Documented env var `DB_PASSWORD`; added **`application-local.properties`** + H2 runtime dependency for profile `local` |

### Code quality (no change required)

- Auth flow: JWT in `Authorization: Bearer`, 401 redirects to `/login`
- Register sends `roleName: 'USER'` matching `RegisterRequest`
- Seeded admin: `admin@example.com` / `admin123` (when DB starts)

---

## Configuration reference

### Backend (`src/main/resources/application.properties`)

| Setting | Value |
|---------|--------|
| Server port | `8080` |
| PostgreSQL URL | `jdbc:postgresql://localhost:5432/ims_db` |
| DB user | `postgres` |
| DB password | `${DB_PASSWORD:changeme}` |
| JWT secret | `${JWT_SECRET:change-me-to-a-secure-random-value}` |
| JWT expiration | `86400000` ms (24h) |
| Swagger UI | `/swagger-ui.html` |

### Local profile (`application-local.properties`)

| Setting | Value |
|---------|--------|
| Database | H2 in-memory `jdbc:h2:mem:ims_local` |
| Activate | `-Dspring-boot.run.profiles=local` |

### Test profile (`src/test/resources/application.properties`)

| Setting | Value |
|---------|--------|
| Database | H2 in-memory `jdbc:h2:mem:ims_test` |
| DDL | `create-drop` |

### Frontend

| Setting | Value |
|---------|--------|
| API base URL | `http://localhost:8080/api/v1` (`frontend/src/api/axios.ts`) |
| Dev server | Vite default port `5173` |

### Environment variables

```powershell
$env:DB_PASSWORD = "your-postgres-password"
$env:JWT_SECRET = "your-long-random-secret"
$env:BREVO_API_KEY = "optional-for-email"
```

---

## How to run after fixes

### Prerequisites

- **Java 17+** (project tested with Java 22)
- **Maven 3.8+**
- **Node.js 18+** and npm
- **PostgreSQL** (production/default profile) **OR** use `local` profile with H2

### PostgreSQL setup (default profile)

```sql
CREATE DATABASE ims_db;
```

```powershell
$env:DB_PASSWORD = "your-postgres-password"
Set-Location "c:\Users\myves\Documents\NE_Templates\Final_java_template"
mvn spring-boot:run
```

### Quick start without PostgreSQL

```powershell
Set-Location "c:\Users\myves\Documents\NE_Templates\Final_java_template"
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

### Frontend

```powershell
Set-Location "c:\Users\myves\Documents\NE_Templates\Final_java_template\frontend"
npm install
npm run dev
```

Open http://localhost:5173 — login with seeded admin after backend is up.

### Validation commands (all passing after review)

```powershell
Set-Location "c:\Users\myves\Documents\NE_Templates\Final_java_template"
mvn -q compile
mvn test

Set-Location "c:\Users\myves\Documents\NE_Templates\Final_java_template\frontend"
npm install
npm run build
npm run lint
```

**Results:**

| Command | Result |
|---------|--------|
| `mvn -q compile` | SUCCESS |
| `mvn test` | 3 tests, 0 failures |
| `npm run build` | SUCCESS |
| `npm run lint` | SUCCESS |
| `mvn spring-boot:run -Dspring-boot.run.profiles=local` | Started on port 8080 |

---

## Project structure

```
Final_java_template/
├── pom.xml                          # Spring Boot 3.2.4, Java 17
├── src/main/java/com/example/ims/   # Controllers, services, security, JPA
├── src/main/resources/
│   ├── application.properties       # PostgreSQL (default)
│   └── application-local.properties # H2 (local dev)
├── src/test/resources/
│   └── application.properties       # H2 (tests)
├── frontend/
│   ├── package.json                 # React 19, Vite 8, Tailwind 4
│   └── src/
│       ├── api/                     # axios + REST services
│       ├── pages/                   # Login, Register, Dashboard, CRUD
│       └── context/                 # Auth provider + hook
└── PROJECT_HEALTH_REPORT.md         # This file
```

---

## Remaining known limitations

1. **Default runtime requires PostgreSQL** with correct `DB_PASSWORD`; wrong password produces startup failure (environment, not application bug).
2. **Brevo email** uses placeholder API key; welcome emails fail silently or log errors unless `BREVO_API_KEY` is set (optional feature).
3. **H2 `local` profile** data is in-memory and lost on restart; use PostgreSQL for persistent environments.
4. **No E2E browser tests** in repo; flows verified by code review and manual runbook above.
5. **Java 22 warnings** from Mockito/ByteBuddy agent are benign on this machine.

---

## Files changed in this health pass

- `pom.xml` — H2 dependency (runtime + tests)
- `src/test/resources/application.properties` — new
- `src/main/resources/application-local.properties` — new
- `frontend/src/pages/Departments.tsx`, `Resources.tsx`, `Transactions.tsx`
- `frontend/src/api/services.ts`
- `frontend/src/lib/statusUtils.ts` — new
- `frontend/src/context/auth-context.ts`, `AuthProvider.tsx`, `useAuth.ts` — new (replaced `AuthContext.tsx`)
- `frontend/src/components/Button.tsx`, `ui/StatusBadge.tsx`, `ui/index.ts`
- `frontend/src/pages/Dashboard.tsx`, layouts, Login, Register
- `frontend/eslint.config.js`
- `frontend/src/App.tsx`
- `PROJECT_HEALTH_REPORT.md` — new
