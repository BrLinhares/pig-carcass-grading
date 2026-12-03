# Pig Carcass Grading System

Web system to receive, grade and classify pig carcasses at the abattoir, from the arrival of the live
batch to the final report signed by the veterinarian. It replaces spreadsheets and paper forms with a
single record that is traceable from the farm to each carcass.

What it covers:

- **Pre-slaughter:** batch reception (GTA, supplier, farm, transport), inspection at reception,
  resting pens and the sample of marked animals. The sample size is calculated from the truckload
  with Cochran's formula (95% confidence, 10% margin).
- **Slaughter:** stunning and bleeding records (animal welfare only, never used in grading).
- **Post-slaughter:** viscera and carcass inspection, carcass weights and measurements, and the
  calculated indicators: average backfat, carcass yield, chilling loss, lean meat yield (RCMR),
  chilled lean meat and lean-to-fat ratio.
- **Meat quality:** pH, color (L, a, b) and water loss give the meat class: **Premium**, PSE, DFD,
  RN or unclassified.
- **Veterinarian:** batch validation, versioned reports, condemnation records and reports.
- **Producer:** read-only access to their own batches and performance feedback.

The full requirements (in Portuguese) are in the
[Software Requirements Specification](https://claude.ai/artifact/HcwKnuKk1FvUVAwERcSm2V).
See [docs/](docs/) for architecture notes, the Portuguese-to-English glossary and the roadmap.

## Repository layout

```
api/      Spring Boot 3 REST API (Java 21, PostgreSQL, Flyway, JWT)
web/      React + TypeScript single-page app (Vite)
docs/     Architecture, glossary and roadmap
docker-compose.yml   PostgreSQL + API + web
```

Code, commits and documentation are in English. The user interface is in Brazilian Portuguese.

## Running with Docker

Requirements: Docker with Compose.

```bash
cp .env.example .env
# Edit .env: set DB_PASSWORD, JWT_SECRET (openssl rand -base64 48),
# ADMIN_EMAIL and ADMIN_PASSWORD for the first administrator.
docker compose up --build
```

- Web app: http://localhost:3000
- API: http://localhost:8080/api/v1
- API documentation (Swagger UI): http://localhost:8080/swagger-ui.html

The first administrator is created on the first start, only when the database has no users. Log in
with it and register suppliers, farms and the other users.

## Running for development

Requirements: Java 21, Maven 3.9+, Node.js 22+ and a PostgreSQL 16 database (you can start only the
database with `docker compose up db`).

API:

```bash
cd api
export DB_URL=jdbc:postgresql://localhost:5432/carcass_grading
export DB_USERNAME=carcass DB_PASSWORD=...        # same values as in .env
export JWT_SECRET=...                             # at least 32 characters
export ADMIN_EMAIL=... ADMIN_PASSWORD=...         # first start only
mvn spring-boot:run
```

Web (proxies `/api` to `localhost:8080`):

```bash
cd web
npm install
npm run dev     # http://localhost:5173
```

## Tests

```bash
cd api && mvn test          # unit tests; integration tests run when Docker is available
cd web && npm run build     # type check and production build
```

The calculation tests reproduce the test cases of the specification (CT01 to CT12) and the sample
size table. GitHub Actions runs both on every pull request.

## Configuration

All settings come from environment variables; see [.env.example](.env.example). No password or
secret is stored in the code. The `.env` file is ignored by Git.

| Variable | Purpose |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection |
| `JWT_SECRET` | Token signing secret, at least 32 characters |
| `JWT_EXPIRATION_MINUTES` | Session length (default 30) |
| `ADMIN_NAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` | First administrator, created when there are no users |
| `CORS_ALLOWED_ORIGINS` | Origins allowed to call the API directly |
