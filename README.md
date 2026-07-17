# Items Service

Enterprise-grade Spring Boot 3 microservice for managing **Users**, **Items** and **Reviews**, with an optimized rating analytics endpoint.

## Tech stack

| Technology | Version / notes |
|---|---|
| Java | 21 LTS |
| Spring Boot | 3.4.x |
| Spring Data JPA / Hibernate | 6.x |
| PostgreSQL | 16 |
| Flyway | schema + seed migrations |
| MapStruct | DTO mapping |
| Springdoc OpenAPI | Swagger UI |
| Testcontainers | integration tests |
| Docker / Compose | one-command run |
| GitHub Actions | CI (build, test, package) |

## Architecture

Layered clean architecture under `com.company.items`:

```text
controller  →  service  →  repository  →  PostgreSQL
                ↑
         DTOs / mappers (entities never exposed)
```

Cross-cutting concerns live in `config`, `configuration`, `exception`, `validation` and `util`.

## Domain model

```text
User 1 ─── * Review * ─── 1 Item
```

- **User**: id, username, email  
- **Item**: id, title, description  
- **Review**: id, rating (0–5), comment  

## Key endpoint

```http
GET /api/v1/items/titles?rating=4.5
```

Response example:

```json
["Book A", "Book C", "Book E"]
```

Validates `rating` with Bean Validation (`@NotNull`, `@ValidRating` → `0 <= rating <= 5`).

### Design decision: `findItemsWithAverageRatingLowerThan`

Implemented with **one JPQL query** using `LEFT JOIN` + `GROUP BY` + `HAVING`:

```java
@Query("""
    SELECT i
    FROM Item i
    LEFT JOIN i.reviews r
    GROUP BY i.id, i.title, i.description
    HAVING COALESCE(AVG(r.rating), 0) < :rating
    """)
List<Item> findItemsWithAverageRatingLowerThan(@Param("rating") Double rating);
```

**Why this approach**

| Goal | How it is achieved |
|---|---|
| Minimize DB round-trips | Single SQL statement; average computed in the database |
| Avoid N+1 | Never iterates items to load reviews one-by-one |
| Include items without reviews | `LEFT JOIN` keeps them; `COALESCE(AVG(...), 0)` → average `0` |
| Filter by average | `HAVING` runs after aggregation (correct SQL semantics) |

Alternatives considered:

- **In-memory averaging after `findAll()`** — loads all reviews, N+1 risk, poor scalability. Rejected.
- **Correlated subquery per row** — correct but usually slower than a single grouped join for this use case.
- **Native SQL** — same plan possible, but JPQL keeps the solution portable and type-safe with entities.

Hibernate 6 generates SQL equivalent to:

```sql
SELECT i.id, i.title, i.description
FROM items i
LEFT JOIN reviews r ON r.item_id = i.id
GROUP BY i.id, i.title, i.description
HAVING COALESCE(AVG(r.rating), 0) < ?
```

The service `getTitles(Double rating)` only maps entities to titles — **no persistence logic** in the service layer.

## Quick start

### Prerequisites

- **JDK 21**
- **Docker** (for Compose and Testcontainers)
- Maven Wrapper included (`./mvnw` / `mvnw.cmd`)

### Option A — Docker Compose (recommended)

```bash
docker compose up --build
```

Service: http://localhost:8081  
Swagger UI: http://localhost:8081/swagger-ui.html  
Health: http://localhost:8081/actuator/health  

> Nota: en Docker el puerto del host es **8081** porque en muchas máquinas Windows el **8080** ya lo usa EnterpriseDB (`httpd`).

### Option B — Local (Maven + PostgreSQL)

1. Start PostgreSQL (or use Compose only for DB):

```bash
docker compose up postgres -d
```

2. Run the app (Windows):

```bash
set JAVA_HOME=C:\Path\To\jdk-21
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

Linux/macOS:

```bash
export JAVA_HOME=/path/to/jdk-21
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Defaults (`application-dev.yml`): host `localhost`, DB `itemsdb`, user/password `items`/`items`.

## Profiles

| Profile | Purpose |
|---|---|
| `dev` | Local development, SQL logging |
| `test` | Automated tests |
| `prod` | Production (env-based credentials, quieter logs) |

Activate with `SPRING_PROFILES_ACTIVE` or `--spring.profiles.active=...`.

## API overview

| Method | Path | Description |
|---|---|---|
| GET | `/api/v1/items/titles?rating=` | Titles with avg rating `< rating` |
| GET/POST/PUT/DELETE | `/api/v1/items` | Item CRUD + pagination/filters |
| GET/POST/PUT/DELETE | `/api/v1/users` | User CRUD |
| GET/POST/DELETE | `/api/v1/reviews` | Review CRUD |

Extras: pagination (`page`, `size`), sorting (`sort`), dynamic filters (`title`, `description`), standard `ApiResponse<T>` wrappers on mutating/list endpoints, CORS via `app.cors.*`, JWT config prepared under `app.security.jwt` (not enforced yet).

## Monitoring

Actuator exposures: `health`, `info`, `metrics` (and `prometheus` path ready).

## Testing

```bash
# Windows
mvnw.cmd test

# Linux/macOS
./mvnw test
```

Includes:

- Unit tests: `ItemServiceImplTest`, `ItemControllerTest`
- Repository tests with Testcontainers PostgreSQL
- Full integration test (`ItemsIntegrationTest`) against real PostgreSQL + Flyway seed data

> Requires Docker for Testcontainers. Without Docker, those tests are skipped (`disabledWithoutDocker = true`).

## Postman / OpenAPI

- Postman: [`postman/Items-API.postman_collection.json`](postman/Items-API.postman_collection.json)
- Static OpenAPI: [`openapi/openapi.yaml`](openapi/openapi.yaml)
- Live OpenAPI JSON: http://localhost:8080/v3/api-docs

## SonarQube (optional)

```bash
mvn clean verify
sonar-scanner
```

See `sonar-project.properties`.

## Project layout

```text
src/main/java/com/company/items
 ├── config              # OpenAPI, CORS, request logging
 ├── configuration       # CorsProperties, JwtProperties (JWT prep)
 ├── controller
 ├── service / impl
 ├── repository
 ├── model/entity
 ├── model/dto
 ├── mapper
 ├── exception
 ├── util
 ├── specification
 └── validation
src/main/resources
 ├── application*.yml
 ├── db/migration        # Flyway V1 schema, V2 seed
 └── logback-spring.xml
```

## Seed data expectations

With `rating=4.5`, expected titles: **Book A**, **Book C**, **Book E**  
(Book B ≈ 4.83 and Book D = 5.0 are excluded; Book C has no reviews → avg 0).

## License

Apache 2.0 (sample project).
