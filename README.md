# TMC Identity Service

## Tech stack

Java 21, Spring Boot 4.1, PostgreSQL 17, and Maven Wrapper.

## Folder structure

- `src/main/java/com/tmc/identity/` — employee lookup, QR issuance, and validation.
- `src/main/resources/` — PostgreSQL and application configuration.
- `src/test/` — tests.
- `sql/` — employee schema and demo data.
- `compose.yaml` — local PostgreSQL with a persistent named volume.

## How to run

Use JDK 21 and Docker. In this repository, copy `.env.example` to `.env` and
set a local password. PostgreSQL is the default Identity profile.

```bash
docker compose up -d --wait
./mvnw spring-boot:run
```

The API runs at `http://127.0.0.1:8081`. PostgreSQL runs at
`127.0.0.1:5433`, database `tmc`, user `tmc`. Both Compose and Identity read
the local `.env` file. Environment variables can override Identity settings.

The first database start creates three demo employees from `sql/demo-data.sql`.
Existing employee rows are preserved. QR issuance and validation read the current
employee status and factory from PostgreSQL. Tokens expire after 30 seconds.
A database failure returns HTTP 503.

To stop or resume PostgreSQL during a demo:

```bash
docker compose stop postgres
docker compose start postgres
```

Data survives container restarts in volume `tmc-postgres-data`.
To run Identity with in-memory demo employees:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.
