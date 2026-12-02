# Voltrielle Backend

Spring Boot REST API for the Voltrielle electric vehicle charging app. It serves charger locations, charger reservations, and Great Britain energy data.

## Features

- List charger locations from a seeded London sample.
- Create, list, and cancel charging reservations.
- Prevent overlapping reservations for the same charger.
- Read generation mix and carbon intensity data from the NESO Carbon Intensity API.
- Find a lower-carbon forecast window for charging durations from one to six hours.

Charger locations are based on ESB Energy's January 2025 London list. This is a historical sample, not a live feed. Current charger availability and public access are not verified. Source: [ESB Energy charge-point locations](https://www.esbenergy.co.uk/docs/default-source/business-solutions/charge-point-locations-jan-2025.pdf).

## Requirements

- Java 21
- Docker Desktop with Docker Compose, or a local PostgreSQL 17 database

## Run locally

From this repository directory, start PostgreSQL:

```powershell
docker compose up -d postgres
```

Start the API:

```powershell
.\mvnw.cmd spring-boot:run
```

The API is available at `http://localhost:8080`.

The default database settings match `docker-compose.yml`. Override them with `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`. Other optional settings are `SERVER_PORT`, `FRONTEND_ORIGIN`, and `CARBON_INTENSITY_BASE_URL`.

## Deploy

The repository includes a `Dockerfile` for platforms that deploy containerized services. Configure a PostgreSQL database and set `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` in the hosting provider. The API listens on the provider's `PORT` value. Set `FRONTEND_ORIGIN` to the deployed frontend's origin so browsers can call the API.

## API routes

| Method | Route | Description |
| --- | --- | --- |
| `GET` | `/api/chargers` | List chargers |
| `GET` | `/api/reservations` | List reservations |
| `POST` | `/api/reservations` | Create a reservation |
| `DELETE` | `/api/reservations/{id}` | Cancel a reservation |
| `GET` | `/api/energy/mix?date=YYYY-MM-DD` | Generation mix for a UTC date; `date` is optional |
| `GET` | `/api/energy/forecast` | Carbon-intensity forecast |
| `GET` | `/api/energy/best-window?hours=2` | Lowest forecast carbon-intensity window, for 1–6 hours |

## Run tests

```powershell
.\mvnw.cmd test
```
