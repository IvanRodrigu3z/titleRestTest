# Items Service

Microservicio Spring Boot 3 prueba BackEnd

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

## API overview

| Method | Path | Description |
|---|---|---|
| GET | `/api/v1/items/titles?rating=` | Titles with avg rating `< rating` |
| GET/POST/PUT/DELETE | `/api/v1/items` | Item CRUD + pagination/filters |
| GET/POST/PUT/DELETE | `/api/v1/users` | User CRUD |
| GET/POST/DELETE | `/api/v1/reviews` | Review CRUD |