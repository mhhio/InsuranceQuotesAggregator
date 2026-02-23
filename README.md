# Insurance Quotes Aggregator

A Spring Boot REST API that stores, retrieves, and aggregates insurance quotes from multiple providers. Supports profile-aware caching (in-JVM for dev, Redis for prod) and ships with Docker Compose stacks for both environments.

---

## Table of Contents

1. [Architecture](#architecture)
2. [Project Structure](#project-structure)
3. [Prerequisites](#prerequisites)
4. [How to Run](#how-to-run)
5. [API Endpoints](#api-endpoints)
6. [Caching Strategy](#caching-strategy)
7. [Error Handling](#error-handling)
8. [Running Tests](#running-tests)
9. [Bulk Data Seeding](#bulk-data-seeding)

---

## Architecture

### Request Flow

```
 Client (curl / Swagger UI)
        │
        ▼
┌───────────────────┐
│  QuoteController  │  @RestController — validates input, maps HTTP ↔ DTOs
└────────┬──────────┘
         │
         ▼
┌───────────────────┐       ┌─────────────────────────────────┐
│  QuoteServiceImpl │◄─────►│  Spring Cache (AOP interceptor) │
│  @Transactional   │       │  @Cacheable / @CacheEvict       │
└────────┬──────────┘       └──────────────┬──────────────────┘
         │                                 │
         │                    ┌────────────┴────────────┐
         │                    │                         │
         │               dev profile              prod profile
         │               (cache2k,            (Redis 7, shared,
         │                in-JVM)              distributed)
         │
         ▼
┌───────────────────┐
│  QuoteRepository  │  Spring Data JPA
│ ProviderRepository│
└────────┬──────────┘
         │
         ▼
┌───────────────────┐
│    Database       │
│  H2 (dev/test)    │
│  PostgreSQL (prod)│
└───────────────────┘
```

### Infrastructure by Profile

```
 dev profile                          prod profile
┌──────────────────────┐             ┌──────────────────────────────────────┐
│                      │             │                                      │
│  ┌────────────────┐  │             │  ┌──────────┐   ┌─────────────────┐  │
│  │   Spring Boot  │  │             │  │ Spring   │   │   PostgreSQL 16 │  │
│  │   API (H2)     │  │             │  │ Boot API │──►│   (port 5432)   │  │
│  │   cache2k      │  │             │  │          │   └─────────────────┘  │
│  └────────────────┘  │             │  │          │   ┌─────────────────┐  │
│                      │             │  │          │──►│   Redis 7       │  │
└──────────────────────┘             │  └──────────┘   │   (port 6379)   │  │
                                     │                  └─────────────────┘  │
                                     └──────────────────────────────────────┘
```

### Layer Responsibilities

| Layer | Class(es) | Responsibility |
|---|---|---|
| Controller | `QuoteController` | HTTP routing, input validation, DTO mapping |
| Service | `QuoteService` / `QuoteServiceImpl` | Business logic, cache annotations, transactions |
| Repository | `QuoteRepository`, `ProviderRepository` | Data access, custom JPQL queries |
| Entity | `Quote`, `Provider` | JPA-mapped domain objects |
| DTO | `QuoteRequest`, `QuoteResponse`, `AggregateResponse`, `BestQuoteItem` | API contract, decoupled from entities |
| Exception | `GlobalExceptionHandler`, custom exceptions | Centralised error responses |
| Config | `CacheConfig`, `ProdCacheConfig`, `DataSeeder`, `OpenApiConfig` | Profile-aware wiring, provider seeding, Swagger |

---

## Project Structure

```
.
├── Dockerfile
├── docker-compose.yml            # Dev stack (H2 + cache2k)
├── docker-compose.prod.yml       # Prod stack (PostgreSQL + Redis + API)
├── scripts/
│   └── seed-quotes.sh            # Bulk data generator
└── src/
    ├── main/
    │   ├── java/com/lookinsure/quotes/
    │   │   ├── config/           # CacheConfig, ProdCacheConfig, DataSeeder, OpenApiConfig
    │   │   ├── controller/       # QuoteController
    │   │   ├── dto/              # QuoteRequest, QuoteResponse, AggregateResponse, BestQuoteItem, ProviderResponse
    │   │   ├── entity/           # Quote, Provider
    │   │   ├── exception/        # GlobalExceptionHandler, QuoteNotFoundException, ProviderNotFoundException, ErrorResponse
    │   │   ├── repository/       # QuoteRepository, ProviderRepository
    │   │   └── service/          # QuoteService (interface), QuoteServiceImpl
    │   └── resources/
    │       ├── application.yml           # Shared config
    │       ├── application-dev.yml       # H2, cache2k, Flyway off
    │       ├── application-prod.yml      # PostgreSQL, Redis, Flyway on
    │       ├── application-test.yml      # H2, simple cache, Flyway off
    │       ├── log4j2-spring.xml
    │       └── db/migration/
    │           ├── V1__init_schema.sql   # Creates provider + quote tables
    │           └── V2__seed_providers.sql
    └── test/
        └── java/com/lookinsure/quotes/
            ├── controller/       # QuoteControllerTest (MockMvc)
            └── service/          # QuoteServiceTest (Mockito)
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17 |
| Maven | 3.9+ |
| Docker + Docker Compose | 24+ (only for Docker options) |

---

## How to Run

### Option A — Local (Maven + H2)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

| URL | Description |
|-----|-------------|
| `http://localhost:8080` | API base |
| `http://localhost:8080/swagger-ui.html` | Swagger UI |
| `http://localhost:8080/api-docs` | OpenAPI JSON |
| `http://localhost:8080/h2-console` | H2 console (JDBC URL: `jdbc:h2:mem:quotesdb`, no password) |
| `http://localhost:8080/actuator/health` | Health check |

### Option B — Docker dev stack (H2 + cache2k, single container)

```bash
docker compose up --build
```

Stop with:
```bash
docker compose down
```

### Option C — Docker prod stack (PostgreSQL 16 + Redis 7 + API)

```bash
docker compose -f docker-compose.prod.yml up --build
```

Stop with:
```bash
docker compose -f docker-compose.prod.yml down -v
```

---

## API Endpoints

| Method | Path | Description | Success | Error |
|--------|------|-------------|---------|-------|
| `POST` | `/quotes` | Create a quote | 201 | 400, 404 |
| `GET` | `/quotes/{id}` | Get quote by ID | 200 | 404 |
| `PUT` | `/quotes/{id}` | Update a quote | 200 | 400, 404 |
| `DELETE` | `/quotes/{id}` | Delete a quote | 204 | 404 |
| `GET` | `/quotes` | List all quotes (paginated, filterable) | 200 | — |
| `GET` | `/quotes/aggregate` | Best quote per coverage type | 200 | — |

Full interactive documentation is available at `http://localhost:8080/swagger-ui.html`.

### Example Requests

**Create a quote:**
```bash
curl -X POST http://localhost:8080/quotes \
  -H "Content-Type: application/json" \
  -d '{"coverageType":"Car","price":1200.00,"providerId":1}'
```

**Get aggregate (best price per coverage type):**
```bash
curl http://localhost:8080/quotes/aggregate | python3 -m json.tool
```

**Paginated list filtered by coverage type:**
```bash
curl 'http://localhost:8080/quotes?coverageType=Car&page=0&size=10&sort=price,asc'
```

### Seeded Providers

Three providers are seeded automatically on startup (`DataSeeder`):

| ID | Name |
|----|------|
| 1 | Dubai National Insurance |
| 2 | Gulf Insurance |
| 3 | Orient Insurance |

---

## Caching Strategy

### How it works

Spring Cache (`@EnableCaching`) uses AOP to intercept service method calls. No manual cache logic is needed in business code — annotations on `QuoteServiceImpl` declare the intent and Spring handles the rest.

Two named caches are defined:

| Cache name | Method | Cache key |
|---|---|---|
| `quote` | `getById(id)` | quote ID |
| `aggregate` | `aggregate()` | constant `"all"` |

**Read path — `@Cacheable`:**

On the first call the method executes normally and the result is stored. Every subsequent call with the same key returns the cached value — the database is never queried.

```
GET /quotes/42  (1st call)  →  cache MISS  →  DB query  →  store in "quote" cache  →  return
GET /quotes/42  (2nd call)  →  cache HIT   →  return cached value (no DB hit)
```

**Write path — `@CacheEvict` / `@Caching`:**

Any mutation removes stale entries so the next read re-fetches fresh data:

```
POST   /quotes      →  evict "aggregate"
PUT    /quotes/{id} →  evict "quote"[id]  +  evict "aggregate"
DELETE /quotes/{id} →  evict "quote"[id]  +  evict "aggregate"
```

### Profile-aware backends

The `CacheManager` bean is selected at startup by the active Spring profile — no application code changes:

| Profile | Backend | Quote TTL | Aggregate TTL | Entry limit |
|---------|---------|-----------|---------------|-------------|
| `dev` / `test` | cache2k (in-JVM) | 10 min | 5 min | 1 000 / 10 |
| `prod` | Redis 7 (distributed) | 10 min | 5 min | unlimited |

**Why Redis in prod?**
In a multi-instance deployment every JVM has its own in-process cache. A write on instance A would not invalidate the cache on instance B, causing stale reads for clients hitting other replicas. Redis is a shared external store, so `@CacheEvict` on any instance removes the entry globally — all replicas immediately serve fresh data on the next request.

---

## Error Handling

All errors return a consistent JSON body:

```json
{
  "status": 404,
  "error": "Quote not found",
  "message": "No quote found with id: 99",
  "timestamp": "2024-03-01T10:15:30Z"
}
```

### Non-existent records → `404 Not Found`

| Scenario | Exception thrown |
|---|---|
| `GET /quotes/{id}` — unknown ID | `QuoteNotFoundException` |
| `PUT /quotes/{id}` — unknown ID | `QuoteNotFoundException` |
| `DELETE /quotes/{id}` — unknown ID | `QuoteNotFoundException` |
| `POST` or `PUT` — unknown `providerId` | `ProviderNotFoundException` |

### Invalid inputs → `400 Bad Request`

Request bodies are validated with Bean Validation (`@Valid`). All violations are collected and returned together.

| Field | Rule |
|---|---|
| `coverageType` | Must not be blank |
| `price` | Must not be null; must be positive |
| `providerId` | Must not be null |

**Example — negative price:**
```bash
curl -X POST http://localhost:8080/quotes \
  -H "Content-Type: application/json" \
  -d '{"coverageType":"Car","price":-10,"providerId":1}'
```
```json
{ "status": 400, "error": "Validation failed", "message": "price must be a positive number" }
```

### Unexpected errors → `500 Internal Server Error`

A catch-all handler ensures any unhandled exception returns a structured JSON body instead of a stack trace.

---

## Running Tests

```bash
mvn test
```

| Test class | Type | What it covers |
|---|---|---|
| `QuoteServiceTest` | Unit (Mockito, no Spring context) | All service methods — success paths and exception paths |
| `QuoteControllerTest` | Integration (MockMvc + `@SpringBootTest`) | All endpoints — correct status codes, response bodies, and error cases |

---

## Bulk Data Seeding

The seed script generates semi-realistic quotes by POSTing concurrently to the running API.

```bash
# Default: 1 000 quotes, localhost:8080, 10 parallel workers
./scripts/seed-quotes.sh

# Custom: 50 000 quotes, 20 parallel workers
./scripts/seed-quotes.sh 50000 http://localhost:8080 20
```

Data distribution:

| Field | Values |
|---|---|
| `coverageType` | Health, Car, Life, Travel, Home, Business (random) |
| `providerId` | 1, 2, 3 (random) |
| `price` | 100.00 – 9999.99 (random) |

Requires `curl`. Uses GNU `parallel` if installed, otherwise falls back to `xargs -P`.
