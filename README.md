# IoT Data Processing Platform — Weather Forecast Microservice

REST microservice that owns the **weather forecast** domain for the IoT platform. It pulls forecasts from the public [Open-Meteo](https://open-meteo.com) API, stores per-location snapshots, and exposes them to the main application over a stable REST contract. The main application talks to this service via Feign.

It is **not** a Spring Boot clone of the notification-svc demo — this is an original microservice with its own bounded context (tracked locations, forecast snapshots, freshness windows).

## Tech Stack

| Layer         | Tooling                                                            |
| ------------- | ------------------------------------------------------------------ |
| Language      | Java 17                                                            |
| Framework     | Spring Boot 3.4.0                                                  |
| Web           | Spring MVC, Bean Validation, springdoc-openapi (Swagger UI)        |
| Persistence   | Spring Data JPA, PostgreSQL 16 (H2 in tests)                       |
| Caching       | Spring Cache + Caffeine (`CaffeineCacheManager`)                   |
| Scheduling    | `@Scheduled` snapshot purge + (optional) refresh                   |
| HTTP client   | `RestClient` against Open-Meteo                                    |
| Test          | JUnit 5, Mockito, Spring Boot Test                                 |
| Coverage gate | JaCoCo, ≥80% line coverage (currently **~89%**)                    |

## Modules

| Package                                | Responsibility                                                  |
| -------------------------------------- | --------------------------------------------------------------- |
| `iot.platform.api.location.*`          | CRUD for tracked locations, owner-scoped                        |
| `iot.platform.api.forecast.service.*`  | Forecast retrieval, caching, snapshot bookkeeping               |
| `iot.platform.api.forecast.client.*`   | Open-Meteo `RestClient` adapter (excluded from coverage gate)   |
| `iot.platform.api.scheduling.*`        | Daily snapshot purge (excluded from coverage gate)              |
| `iot.platform.api.exception.*`         | Domain exceptions + `@RestControllerAdvice` translation         |

## Running locally

```bash
# 1) Start the forecast database from the root compose file
cd .. && docker compose up -d postgres-forecast

# 2) Run the service
cd IoT-Data-Processing-Platform-API
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Service base URL: <http://localhost:8081>
Swagger UI: <http://localhost:8081/swagger-ui/index.html>
Health: <http://localhost:8081/actuator/health>

## Tests + coverage

```bash
./mvnw verify
open target/site/jacoco/index.html
```

Coverage exclusions: the Open-Meteo `RestClient` adapter and the scheduler (both integration-bound). All domain services & controllers are exercised by unit + `@SpringBootTest` slices.

## REST contract (consumed by the main app via Feign)

| Method | Path                                                         | Notes                                                  |
| ------ | ------------------------------------------------------------ | ------------------------------------------------------ |
| POST   | `/api/locations`                                             | Register a location                                    |
| GET    | `/api/locations`                                             | List tracked locations                                 |
| DELETE | `/api/locations/{id}`                                        |                                                        |
| GET    | `/api/forecast?lat={lat}&lon={lon}&days={n}`                | Cached forecast for an ad-hoc coordinate              |
| GET    | `/api/forecast/locations/{id}`                              | Cached forecast for a tracked location                 |
| GET    | `/api/forecast/locations/{id}/snapshots`                    | Historical forecast snapshots                          |

All responses use a `WeatherForecastResponse` envelope with daily entries that pair predicted temperature & humidity.

## Configuration

| Variable        | Default                                  | Purpose                          |
| --------------- | ---------------------------------------- | -------------------------------- |
| `DB_USERNAME`   | `postgres`                               | Postgres user                    |
| `DB_PASSWORD`   | `postgres`                               | Postgres password                |
| `FORECAST_BASE_URL` | `https://api.open-meteo.com/v1`     | Open-Meteo base URL              |
| `SERVER_PORT`   | `8081`                                   | HTTP port                        |
