# Architecture

Client-server in layers: the React app calls a REST API in Spring Boot, which stores data in
PostgreSQL. The future mobile app (React Native) will use the same API, so every business rule
lives in the backend services and nothing is calculated in the browser.

```
web (React)  ──HTTP/JSON──▶  api (Spring Boot)  ──JPA──▶  PostgreSQL 16
                              controller → service → repository
```

## Backend packages

`com.brlinhares.carcassgrading`

| Package | Contents |
| --- | --- |
| `controller` | REST routes under `/api/v1`, role checks with `@PreAuthorize` |
| `service` | Business rules, transactions and the audit trail |
| `service.calculation` | Pure calculation classes, no database: carcass indicators, meat quality class, sample size |
| `repository` | Spring Data JPA repositories |
| `model` | JPA entities and enums (21 entities) |
| `dto` | Request and response records |
| `security` | JWT issuing and validation, user lookup |
| `config` | Application properties, OpenAPI, first administrator |
| `exception` | Errors in Problem Details format (RFC 7807) |

## Database

The full model (ER diagram and data dictionary) is in [database.md](database.md).

The schema is versioned with Flyway (`api/src/main/resources/db/migration`) and Hibernate only
validates it (`ddl-auto: validate`).

- `V1__initial_schema.sql`: all tables of SRS section 8.
- `V2__reference_data.sql`: pathology codes 1 to 39, organ codes 40 to 48, the first formula
  version and the sampling parameters.

## Calculations

Formula coefficients and quality class thresholds are stored per version in `formula_versions`
(JSON columns). Each carcass keeps the id of the version used, so changing a formula never
recalculates validated batches (RN11). Current values (SRS 5.1 and 5.2):

- Average backfat (GM) = mean of the three backfat measurements.
- RCMR (%) = 65.92 − 0.685·GM + 0.094·PM − 0.026·chilled half-carcass weight.
- Chilled lean meat (kg) = 7.38 − 0.48·GM + 0.059·PM + 0.525·hot half-carcass weight.
- Total carcass (kg) = hot half-carcass weight × 2.05.
- Hue = arctan(b / a) in degrees; chroma = √(a² + b²); water loss = 1 − final / initial weight.
- Meat class: first matching rule among Premium, PSE, DFD and RN; otherwise unclassified and
  flagged for the veterinarian.

All weights are of the left half carcass. The sample size uses Cochran's formula with finite
population correction, rounded up, never above the truckload.

## Security

- Login with e-mail and password; passwords are BCrypt hashes.
- The API issues a JWT (HS256) valid for 30 minutes by default. The token carries the user id and
  role; the role is checked on every route (RNF05).
- Profiles: `VETERINARIAN`, `RECEPTION_OPERATOR`, `GRADING_OPERATOR`, `MANAGER`, `ADMIN`,
  `PRODUCER`.
- The signing secret, database password and first administrator come from environment variables.
- In production the API must run behind HTTPS (RNF04).

## Errors

Every error is a Problem Details JSON. Business rule violations carry the SRS rule id in `rule`,
and validation errors list the invalid fields in `errors`:

```json
{"status": 422, "detail": "Valores fora da faixa esperada: profundidade do músculo. Confirme ou corrija.", "rule": "RN03"}
```
