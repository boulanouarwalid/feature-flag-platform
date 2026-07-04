# Feature Flag Platform

A production-grade feature flag management system built with Spring Boot 4.1 and React 19. Designed for gradual rollouts, A/B testing, and real-time flag evaluation with multi-strategy support.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [How to Run](#how-to-run)
- [Docker Setup](#docker-setup)
- [API Endpoints](#api-endpoints)
- [Curl Examples](#curl-examples)
- [Design Decisions](#design-decisions)
- [Trade-offs](#trade-offs)
- [Future Improvements](#future-improvements)

---

## Overview

The Feature Flag Platform enables teams to:

- Manage feature flags organized by **Domain**
- Attach multiple **evaluation strategies** per flag (percentage rollout, allowlist, environment targeting)
- Evaluate flags via a REST API with **AND-logic** — all active strategies must pass
- View an audit trail of all changes (AOP-based, no manual logging)
- Monitor flag health via a dashboard (totals, enabled/disabled breakdown, strategy distribution)
- Use a React frontend with i18n (EN/FR)

---

## Architecture

```
┌──────────────────────────────────────────────────────────┐
│                     Frontend (React)                      │
│     TanStack Query · React Router · Recharts · i18n      │
│                    localhost:5173                         │
└──────────────────────┬───────────────────────────────────┘
                       │ /api/* (Vite proxy)
┌──────────────────────▼───────────────────────────────────┐
│                  REST Controllers                         │
│  DomainController  │  FeatureController                   │
│  StrategyController│  EvaluationController                │
│  AuditController   │  DashboardController                 │
└──────┬───────────────────────┬───────────────────────────┘
       │                       │
┌──────▼──────────┐   ┌───────▼───────────────────────────┐
│  Service Layer   │   │  @AuditLogAnnotation (AOP)        │
│  DomainService   │   │  AuditAspect intercepts methods   │
│  FeatureService  │   │  logs Action + EntityType + ID   │
│  StrategyService  │   └─────────────────────────────────┘
│  EvaluationService│
│  AuditService     │
│  DashboardService │
└──────┬──────────┘
       │
┌──────▼──────────────────────────────────────────────────┐
│              Evaluation Engine                           │
│  ┌────────────────────────────────────────────────────┐  │
│  │  EvaluationEngine (AND-logic)                      │  │
│  │  Iterates all active strategies for a feature flag  │  │
│  │  Returns false if ANY active strategy fails        │  │
│  │  Fail-safe: malformed config → false               │  │
│  └────┬──────────┬──────────┬─────────────────────────┘  │
│       │          │          │                            │
│  ┌────▼──┐ ┌────▼────┐ ┌───▼──────────┐                │
│  │  PERC  │ │ALLOWLIST│ │ ENVIRONMENT  │                │
│  │  ENTA  │ │         │ │              │                │
│  │  GE    │ │         │ │              │                │
│  └───────┘ └─────────┘ └──────────────┘                │
└─────────────────────────────────────────────────────────┘
       │
┌──────▼──────────────────────────────────────────────────┐
│              JPA Repositories                            │
│  DomainRepository  │  FeatureRepository                  │
│  StrategyRepository │  AuditRepository                   │
└──────┬──────────────────────────────────────────────────┘
       │
┌──────▼──────────────────────────────────────────────────┐
│            PostgreSQL 17 (Docker)                        │
│                    port 5432                             │
└─────────────────────────────────────────────────────────┘
```

### Caching Layer

```
EvaluationService.evaluate()
  → @Cacheable("evaluation")
  → Key: featureKey + userId + environment
  → Invalidated (@CacheEvict allEntries) on:
      - Feature toggle / delete
      - Strategy add / delete
```

---

## Technologies

### Backend
| Technology | Purpose |
|---|---|
| Java 17 + Spring Boot 4.1 | Core framework |
| Spring Data JPA + Hibernate | ORM |
| PostgreSQL 17 | Production database |
| H2 | Test database |
| Spring AOP + AspectJ | Audit aspect |
| Spring Cache (ConcurrentMap) | Evaluation result caching |
| springdoc-openapi 3.0.3 | OpenAPI / Swagger UI |
| Lombok | Boilerplate reduction |
| JUnit 5 + Mockito | Testing |
| Maven | Build |

### Frontend
| Technology | Purpose |
|---|---|
| React 19 | UI framework |
| Vite 8 | Build tool + dev server |
| TanStack Query 5 | Server state management |
| React Router 7 | Client-side routing |
| Recharts 3 | Dashboard charts |
| Custom i18n context | Internationalization (EN/FR) |

---

## How to Run

### Prerequisites
- Java 17+
- Node.js 20+
- Docker

### Step 1: Start PostgreSQL

```bash
cd feature-flag-platform
docker compose up -d
```

### Step 2: Configure Environment

The `.env` file (already provided) contains:

```
POSTGRES_DB=featureflagsDB
POSTGRES_USER=postgres
POSTGRES_PASSWORD=2163
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/featureflagsDB
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=2163
```

### Step 3: Start the Backend

```bash
# feature-flag-platform/
./mvnw.cmd spring-boot:run
```

The API starts on **http://localhost:8080**.

Swagger UI: **http://localhost:8080/swagger-ui.html**

### Step 4: Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

The UI starts on **http://localhost:5173**.

In development, the Vite dev server proxies `/api/*` requests to `http://localhost:8080`, so no CORS issues.

---

## Docker Setup

### docker-compose.yml

```yaml
services:
  postgres:
    image: postgres:17-alpine
    container_name: ff-postgres
    ports:
      - "5432:5432"
    environment:
      POSTGRES_DB: ${POSTGRES_DB:-featureflags}
      POSTGRES_USER: ${POSTGRES_USER:-postgres}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:-2163}
    volumes:
      - pgdata:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
```

### Relevant Commands

```bash
# Start
docker compose up -d

# Stop
docker compose down

# Wipe data and start fresh
docker compose down -v && docker compose up -d
```

---

## API Endpoints

### Domains

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/domains` | Create a domain |
| `GET` | `/api/domains` | List all domains |
| `GET` | `/api/domains/{id}` | Get domain by ID |
| `GET` | `/api/domains/by-name/{name}` | Get domain by name |
| `PUT` | `/api/domains/{id}` | Update domain |
| `DELETE` | `/api/domains/{id}` | Delete domain |

### Features

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/features` | Create a feature flag |
| `GET` | `/api/features` | List all features |
| `GET` | `/api/features/{key}` | Get feature by key |
| `PUT` | `/api/features/{key}` | Update feature |
| `PATCH` | `/api/features/{key}/toggle` | Toggle feature enabled/disabled |
| `DELETE` | `/api/features/{key}` | Delete feature |

### Strategies

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/features/{featureKey}/strategies` | Add strategy |
| `GET` | `/api/features/{featureKey}/strategies` | List strategies |
| `DELETE` | `/api/features/{featureKey}/strategies/{id}` | Delete strategy |

### Evaluation

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/evaluate/{featureKey}?userId={id}&environment={env}` | Evaluate a flag |

### Audit

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/audit?page=0&size=50` | Paginated audit log |

### Dashboard

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/dashboard/summary` | Aggregate metrics |

---

## Curl Examples

```bash
# ── 1. Create a domain ──────────────────────────────────
curl -s -X POST http://localhost:8080/api/domains \
  -H 'Content-Type: application/json' \
  -d '{"name":"billing","description":"Billing domain"}'

# ── 2. Create a feature flag ────────────────────────────
curl -s -X POST http://localhost:8080/api/features \
  -H 'Content-Type: application/json' \
  -d '{"key":"new-invoice","domainId":1,"description":"New invoice UI"}'

# ── 3. Add a PERCENTAGE strategy (50% rollout) ──────────
curl -s -X POST http://localhost:8080/api/features/new-invoice/strategies \
  -H 'Content-Type: application/json' \
  -d '{"type":"PERCENTAGE","config":"{\"percentage\":50}"}'

# ── 4. Evaluate ─────────────────────────────────────────
curl -s "http://localhost:8080/api/evaluate/new-invoice?userId=user-a&environment=production"

# ── 5. Add an ALLOWLIST strategy ────────────────────────
curl -s -X POST http://localhost:8080/api/features/new-invoice/strategies \
  -H 'Content-Type: application/json' \
  -d '{"type":"ALLOWLIST","config":"{\"userIds\":\"user-a,user-b\"}"}'

# ── 6. Add an ENVIRONMENT strategy ──────────────────────
curl -s -X POST http://localhost:8080/api/features/new-invoice/strategies \
  -H 'Content-Type: application/json' \
  -d '{"type":"ENVIRONMENT","config":"{\"environments\":\"production,staging\"}"}'

# ── 7. Check audit log ──────────────────────────────────
curl -s "http://localhost:8080/api/audit?page=0&size=50" | jq

# ── 8. Dashboard summary ────────────────────────────────
curl -s http://localhost:8080/api/dashboard/summary | jq
```

Example evaluate response:

```json
{
  "featureKey": "new-invoice",
  "userId": "user-a",
  "environment": "production",
  "enabled": true
}
```

---

## Design Decisions

### Why the Strategy Pattern

**Strategy Pattern** decouples evaluation logic from the evaluation engine. Each strategy type (`PERCENTAGE`, `ALLOWLIST`, `ENVIRONMENT`) is a separate `@Component` implementing `StrategyEvaluator`. The `EvaluationEngine` auto-discovers all implementations via `List<StrategyEvaluator>` injection and dispatches to the correct evaluator by type.

**Benefits:**
- Adding a new strategy type requires **zero changes** to the engine — just create a new `@Component` and add the enum value
- Each evaluator is independently testable
- Strategy logic is isolated; a bug in one evaluator doesn't affect others

### Why Constructor Injection

Spring Boot 4 + Lombok `@RequiredArgsConstructor` generates constructor injection for all `final` fields. This is the Spring-recommended approach over field injection:

- **Immutability**: Dependencies can be marked `final`
- **Testability**: No reflection needed in tests — pass mocks via the constructor
- **Explicit**: All dependencies are visible in the constructor signature
- **Null safety**: Spring guarantees all constructor parameters are injected

### Why DTOs

DTOs decouple the API contract from the entity model:

- **Security**: Entity internals (e.g., Hibernate lazy-loaded collections) are never exposed to clients
- **Stability**: API contract is unaffected by entity schema changes
- **Control**: DTOs can aggregate data from multiple entities (e.g., `FeatureDto` includes `domainId` + `domainName`)
- **Validation**: DTOs carry `@NotBlank`, `@NotNull` annotations; entities stay clean

### Cache Invalidation Strategy

Evaluation results are cached with `@Cacheable(value = "evaluation")`. The cache is **fully invalidated** (`@CacheEvict(allEntries = true)`) whenever a feature is toggled on/off or a strategy is added/removed.

**Why allEntries?**
- Spring's `@CacheEvict` does not natively support key-pattern eviction (e.g., evict all keys starting with `featureKey`)
- For a feature flag platform with hundreds of flags and thousands of evaluations, the cost of a full cache flush is negligible
- Simpler to reason about: any mutation clears the evaluation cache

### Audit Approach

Auditing is implemented as a **cross-cutting concern via AOP**:

1. An annotation `@AuditLogAnnotation(action, entityType)` marks service methods
2. `AuditAspect` (`@Around`) intercepts execution, captures the result, extracts the entity ID from the return DTO (or from method args for DELETE operations), and persists an `AuditLog` entry
3. The aspect fires **after** the method succeeds — only successful operations are logged

**Why AOP over service calls or JPA listeners?**
- **Zero business logic pollution**: Services don't call audit methods
- **Automatic coverage**: Any new service method annotated with `@AuditLogAnnotation` is audited without code changes
- **JPA listeners** (`@PostPersist`, etc.) cannot access the HTTP context or the action type reliably — AOP gives full control over what gets logged and when

### AND-Logic Evaluation

All active strategies are evaluated with **AND semantics**: if any active strategy rejects the request, the feature is **OFF**. This is a **fail-safe** design:

- A missing evaluator → `false`
- A malformed config → `false`
- An exception during evaluation → `false`

This ensures that configuration errors cause the flag to be off (safe) rather than on (potentially dangerous).

### Stable Rollout via Deterministic Hashing

The `PERCENTAGE` strategy uses `Math.floorMod((userId + ":" + featureKey).hashCode(), 100)` to assign each user to a bucket (0-99). This is:

- **Stable**: Same user + feature always produces the same bucket
- **Uniform**: `hashCode()` distributes evenly across 0-99
- **Independent**: Including the feature key in the hash prevents correlation across features

---

## Trade-offs

| Decision | Trade-off |
|---|---|
| **allEntries cache eviction** | Simple and correct, but flushes all cached evaluations on any strategy change. Acceptable for <100k keys. For larger scale, use Redis or a per-feature cache region. |
| **ConcurrentMap cache** | No TTL, no persistence, local to one JVM. Adequate for a single-instance deployment. For horizontal scaling, replace with Redis (Spring Boot auto-configures). |
| **Custom i18n context** | Zero dependencies, but no ICU message formatting, no pluralization, no lazy-loading of locales. For 40+ labels, this is sufficient. For a larger app, use `react-i18next`. |
| **Custom CSS (no framework)** | Lighter bundle, full control, but requires manual responsive design. No component library overhead. |
| **Audit as a separate table** | Decoupled from business entities, but queries need joins to correlate audits with features. Acceptable because audits are append-only and queried separately. |
| **@Transactional on services** | Simplifies lazy-loading and ensures atomicity, but extends transaction scope. No performance impact at this scale. |
| **H2 for testing** | Fast in-memory tests, but H2 has subtle SQL differences from PostgreSQL (reserved words, data types). Handled by renaming columns (`feature_key`, `day_group`). |

---

## Future Improvements

### Backend
- **Redis-backed cache** with TTL and per-feature eviction for horizontal scaling
- **WebSocket push** for real-time dashboard updates instead of polling
- **Spring Security + JWT** for authentication and role-based access
- **JaCoCo coverage** with minimum coverage thresholds in CI
- **GitHub Actions CI** for automated `mvn verify` on every push
- **Controller-layer integration tests** (`@WebMvcTest`) for isolated endpoint validation

### Frontend
- **Strategy editing** (currently add/delete only, no update)
- **Feature flag archiving** (soft delete for historical retention)
- **Dark mode** toggle
- **Expandable audit details** per feature
- **Pagination for audit log** in the UI (currently uses API pagination but no UI controls)

### Infrastructure
- **Docker Compose for full stack** (backend + frontend + database) with `Dockerfile` for each service
- **nginx reverse proxy** for production frontend serving
- **AWS/GCP deployment** with RDS PostgreSQL and ECS/EKS
