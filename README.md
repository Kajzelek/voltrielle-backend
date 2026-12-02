# ChargeWise

ChargeWise is an electric vehicle charging planner. The assignment calls for a separate web frontend, a backend API, cloud-hosted data storage, three days of Great Britain energy mix data, a green charging window calculator, and persistent charger reservations.

## Planned structure

- `frontend/` - React + TypeScript single-page application.
- `src/main/java/` - Spring Boot REST API.
- PostgreSQL - charger and reservation storage.

## Local development

1. Start PostgreSQL with `docker compose up -d postgres`.
2. Run the backend with `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
3. Run the frontend from `frontend/` with `npm install` and `npm run dev`.

The API uses `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `SERVER_PORT`, `FRONTEND_ORIGIN`, and `CARBON_INTENSITY_BASE_URL` environment variables. Local database defaults match `docker-compose.yml`.

## External energy data

The application uses the official NESO Carbon Intensity API. Generation mix is available for current and historical settlement periods; forward regional carbon intensity forecasts are available up to 48 hours. The UI/API must label those as different measures and show unavailable future generation mix as unavailable instead of inventing values.

## Charger sample data

The backend seeds a set of London charger locations from ESB Energy's January 2025 charge-point list to make search and reservation flows usable in a demo. This is a historical snapshot, not a live feed: charger status and current public access are not verified. Source: https://www.esbenergy.co.uk/docs/default-source/business-solutions/charge-point-locations-jan-2025.pdf

## Delivery checklist

- [ ] Responsive Polish and English frontend with light/dark themes.
- [ ] Three day energy-mix overview and renewable share calculation.
- [ ] Greenest charging window for a 1-6 hour duration.
- [ ] Charger list, reservation creation, calendar/list view, and cancellation.
- [ ] API validation and overlap protection per charger.
- [ ] Backend and frontend tests for the main calculations and reservation rules.
- [ ] Deployment and hosted database configuration documented.
