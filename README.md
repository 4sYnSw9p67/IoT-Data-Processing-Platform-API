# IoT Data Processing Platform — Weather Forecast Microservice

REST microservice that owns the **weather forecast** domain for the IoT platform. It pulls forecasts from the public Open-Meteo API, stores them, and exposes them to the main application via a stable REST contract. The main application talks to this service through Feign.

This service is intentionally not a notification-svc clone — it owns its own bounded context (tracked locations, forecasts, forecast accuracy snapshots) and provides original domain logic.

## Tech Stack

- Java 17, Spring Boot 3.4.0
- Spring Web, Spring Data JPA
- Spring Cache (in-process Caffeine-style caching of forecasts)
- Spring Scheduling
- PostgreSQL 16, H2 (tests)
- springdoc-openapi (Swagger UI)
- JaCoCo (≥80% line coverage gate)

## Features

(filled in as phases land)

## Running

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Runs on port 8081. The main application is configured to call it at `FORECAST_SERVICE_URL`.
