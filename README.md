# Insurance Quotes Aggregator

A Spring Boot REST API that stores, retrieves, and aggregates insurance quotes from multiple providers.

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 17 |
| Maven | 3.9+ |
| Docker + Docker Compose | 24+ |

---

## How to Run

### Option A — Local (Maven + H2)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

- API: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:quotesdb`, no password)
- Health: `http://localhost:8080/actuator/health`

### Option B — Docker dev stack (H2 + cache2k, single container)

```bash
docker compose up --build
```

Stops with:
```bash
docker compose down
```

### Option C — Docker prod stack (PostgreSQL 16 + Redis 7 + API)

```bash
docker compose -f docker-compose.prod.yml up --build
```

Stops with:
```bash
docker compose -f docker-compose.prod.yml down -v
```

---

## API Endpoints

| Method | Path | Description | Status |
|--------|------|-------------|--------|
| `POST` | `/quotes` | Create a quote | 201 |
| `GET` | `/quotes/{id}` | Get quote by ID | 200 / 404 |
| `PUT` | `/quotes/{id}` | Update a quote | 200 / 404 |
| `DELETE` | `/quotes/{id}` | Delete a quote | 204 / 404 |
| `GET` | `/quotes` | List all quotes (paginated) | 200 |
| `GET` | `/quotes/aggregate` | Best quote per coverage type | 200 |

### Example Requests

**Create a quote:**
```bash
curl -X POST http://localhost:8080/quotes \
  -H "Content-Type: application/json" \
  -d '{"coverageType":"Car","price":1200.00,"providerId":1}'
```

**Aggregate (best price per coverage type):**
```bash
curl http://localhost:8080/quotes/aggregate | python3 -m json.tool
```

**Paginated list filtered by type:**
```bash
curl 'http://localhost:8080/quotes?coverageType=Car&page=0&size=10&sort=price,asc'
```

### Seeded Providers

| ID | Name |
|----|------|
| 1 | Dubai National Insurance |
| 2 | Gulf Insurance |
| 3 | Orient Insurance |

---

## Caching Strategy

Spring Cache is used with profile-aware backends:

| Profile | Backend | Quote TTL | Aggregate TTL |
|---------|---------|-----------|---------------|
| `dev` | cache2k (in-JVM) | 10 min | 5 min |
| `prod` | Redis 7 (distributed) | 10 min | 5 min |

**Cached endpoints:**

- `GET /quotes/{id}` — cached by quote ID. Evicted on `PUT` or `DELETE` of that quote.
- `GET /quotes/aggregate` — single cached entry. Evicted on any create, update, or delete.

**Why Redis in prod?**
In a multi-instance deployment, each JVM would have its own Caffeine/cache2k cache. A write on instance A would not invalidate the cache on instance B. Redis is a shared external store, so `@CacheEvict` on any instance removes the entry globally — all replicas immediately serve fresh data on the next request.

---

## Running Tests

```bash
./mvnw test
```

Test coverage includes:
- `QuoteServiceTest` — unit tests for all service methods with Mockito (no Spring context)
- `QuoteControllerTest` — MockMvc integration tests for all endpoints including error cases

---

## Bulk Data Seeding

The seed script generates semi-realistic quotes by POSTing to the running API.

```bash
# Default: 1000 quotes, localhost:8080, 10 parallel workers
./scripts/seed-quotes.sh

# Custom: 50 000 quotes, 20 parallel workers
./scripts/seed-quotes.sh 50000 http://localhost:8080 20
```

Data distribution:
- **Coverage types** (random): Health, Car, Life, Travel, Home, Business
- **Providers** (random): IDs 1–3
- **Price** (random): 100.00 – 9999.99

Requires `curl`. Uses `parallel` if installed, otherwise `xargs -P`.

---

## Project Structure

```
src/main/java/com/lookinsure/quotes/
├── config/          # CacheConfig (dev), ProdCacheConfig (prod), DataSeeder
├── controller/      # QuoteController
├── dto/             # QuoteRequest, QuoteResponse, AggregateResponse, ...
├── entity/          # Provider, Quote
├── exception/       # GlobalExceptionHandler, custom exceptions
├── repository/      # QuoteRepository, ProviderRepository
└── service/         # QuoteService (interface), QuoteServiceImpl
```
