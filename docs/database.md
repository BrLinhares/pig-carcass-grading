# Database model

PostgreSQL 16. The schema is created and versioned by Flyway
(`api/src/main/resources/db/migration`); Hibernate only validates it (`ddl-auto: validate`), so any
change to a table starts with a new migration `V<n>__<description>.sql`, never by editing an old one.

The data model follows SRS section 8 (in Portuguese). [glossary.md](glossary.md) maps the
Portuguese entity names to the tables below.

## Conventions

- Table and column names in English, `snake_case`, tables in the plural.
- Every primary key is `id BIGINT GENERATED ALWAYS AS IDENTITY`, except `organs`, whose key is the
  fixed code 40 to 48 of the slaughterhouse spreadsheet.
- Timestamps are `TIMESTAMPTZ` stored in UTC; calendar days are `DATE`.
- Enums are stored as their name in `VARCHAR` (`@Enumerated(EnumType.STRING)`). The database does
  not check the values; the API does.
- Units are part of the column name: `_kg`, `_g`, `_cm`, `_cm2`, `_mm`, `_pct`, `_c` (°C),
  `_sec`, `_minutes`, `_hours`.
- **Carcass weights are of the left half carcass** (`hot_weight_kg`, `chilled_weight_kg`); the
  whole carcass is `total_carcass_kg` = hot half × 2.05.
- Calculated values (average backfat, RCMR, meat class, density...) are calculated by the API and
  stored, together with the formula version used, so a later formula change never alters a
  validated batch (RN11).
- Rows are not deleted: suppliers, users and pathologies are deactivated (`active = false`).
  Creates and updates are recorded in `audit_logs`.

## Entity-relationship diagram

The main axis is supplier → farm → batch → pig → carcass, which gives the traceability of every
carcass back to its producer (RNF13). Only keys and the columns that explain a relationship are
shown; the full column list is in the [data dictionary](#data-dictionary).

```mermaid
erDiagram
    suppliers ||--o{ farms : "owns"
    suppliers ||--o{ users : "producer login"
    farms ||--o{ batches : "sends"
    users ||--o{ batches : "technical manager / inspector"
    batches ||--o| reception_inspections : "has"
    batches ||--o| resting_pens : "has"
    batches ||--o| stunnings : "has"
    batches ||--o{ pigs : "sampled animals"
    batches ||--o{ condemnations : "has"
    batches ||--o{ inspection_reports : "versions"
    users ||--o{ inspection_reports : "signs"
    pigs ||--o| bleedings : "has"
    pigs ||--o| carcasses : "becomes"
    pigs |o--o{ condemnations : "optional"
    formula_versions ||--o{ carcasses : "calculated with"
    carcasses ||--o| meat_qualities : "has"
    carcasses ||--o| carcass_inspections : "has"
    carcasses ||--o{ organ_inspections : "has"
    carcasses ||--o{ lesions : "has"
    users ||--o{ carcass_inspections : "veterinarian"
    organs ||--o{ organ_inspections : "inspected organ"
    pathologies |o--o{ organ_inspections : "finding"
    organs ||--o{ condemnations : "organ"
    pathologies ||--o{ condemnations : "cause"
    users ||--o{ condemnations : "veterinarian"
    users |o--o{ audit_logs : "performed"

    suppliers {
        bigint id PK
        varchar tax_id UK "CPF or CNPJ"
        varchar legal_name
        boolean active
    }
    users {
        bigint id PK
        varchar email UK
        varchar role
        bigint supplier_id FK "only for PRODUCER"
        boolean active
    }
    farms {
        bigint id PK
        bigint supplier_id FK
        varchar name
    }
    batches {
        bigint id PK
        varchar number UK
        bigint farm_id FK
        bigint technical_manager_id FK
        bigint inspector_id FK
        int load_size
        int sample_size
        varchar status
    }
    reception_inspections {
        bigint id PK
        bigint batch_id FK,UK
    }
    resting_pens {
        bigint id PK
        bigint batch_id FK,UK
    }
    stunnings {
        bigint id PK
        bigint batch_id FK,UK
    }
    pigs {
        bigint id PK
        bigint batch_id FK
        int number "unique per batch"
    }
    bleedings {
        bigint id PK
        bigint pig_id FK,UK
    }
    carcasses {
        bigint id PK
        bigint pig_id FK,UK
        bigint formula_version_id FK
        double hot_weight_kg "half carcass"
        double lean_meat_yield_pct "RCMR"
    }
    meat_qualities {
        bigint id PK
        bigint carcass_id FK,UK
        varchar meat_class
    }
    carcass_inspections {
        bigint id PK
        bigint carcass_id FK,UK
        bigint veterinarian_id FK
        varchar destination
    }
    organ_inspections {
        bigint id PK
        bigint carcass_id FK
        int organ_code FK
        bigint pathology_id FK
    }
    lesions {
        bigint id PK
        bigint carcass_id FK
    }
    pathologies {
        bigint id PK
        int code UK "1 to 39"
    }
    organs {
        int code PK "40 to 48"
    }
    condemnations {
        bigint id PK
        bigint batch_id FK
        bigint pig_id FK "optional"
        bigint pathology_id FK
        int organ_code FK
        bigint veterinarian_id FK
        date condemnation_date
        double weight_kg
    }
    formula_versions {
        bigint id PK
        jsonb coefficients
        jsonb quality_ranges
        timestamptz valid_from
    }
    sampling_parameters {
        bigint id PK
        timestamptz valid_from
    }
    inspection_reports {
        bigint id PK
        bigint batch_id FK
        int version "unique per batch"
        bigint veterinarian_id FK
    }
    audit_logs {
        bigint id PK
        bigint user_id FK
        varchar entity
        bigint entity_id
    }
```

`sampling_parameters` has no relationship: the API reads the row with the latest `valid_from` when
it calculates a sample size.

## Implementation status

All 21 tables already exist in `V1__initial_schema.sql`. Some of them have entity and table but
no screen or route yet; they are filled by the next modules of the [roadmap](roadmap.md).

| Group | Tables | Status |
| --- | --- | --- |
| Access | `users`, `audit_logs` | In use |
| Registration | `suppliers`, `farms` | In use |
| Pre-slaughter | `batches`, `reception_inspections`, `resting_pens`, `pigs` | In use |
| Grading | `carcasses`, `meat_qualities` | In use |
| Parameters | `formula_versions`, `sampling_parameters`, `pathologies`, `organs` | In use (read only; editing screens are planned, RF21, RF28, RF38) |
| Slaughter | `stunnings`, `bleedings` | Table only; next module (RF24, RF25) |
| Inspection | `carcass_inspections`, `organ_inspections`, `lesions`, `condemnations` | Table only; next module (RF14, RF26, RF31, RF32) |
| Report | `inspection_reports` | Table only; batch validation module (RF16, RF17) |

## Data dictionary

Columns marked *calc* are calculated by the API, not typed by the user.

### users

System users. A producer user is linked to its supplier and sees only that supplier's batches
(RN26).

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| name | varchar(150) | no | Full name |
| email | varchar(150) | no | Login, unique |
| password_hash | varchar(100) | no | BCrypt hash, never the password |
| role | varchar(30) | no | `VETERINARIAN`, `RECEPTION_OPERATOR`, `GRADING_OPERATOR`, `MANAGER`, `ADMIN`, `PRODUCER` |
| crmv | varchar(30) | yes | Veterinary council registration, for veterinarians |
| supplier_id | bigint | yes | FK `suppliers`, required for `PRODUCER` |
| active | boolean | no | Inactive users cannot log in |
| created_at | timestamptz | no | |

### suppliers

Pig suppliers ("fornecedores de suínos", the producers).

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| legal_name | varchar(200) | no | Name or company name |
| tax_id | varchar(18) | no | CPF or CNPJ, unique |
| address, phone, email | varchar | yes | Contact |
| active | boolean | no | |

### farms

Farms of a supplier. A batch comes from one farm.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| supplier_id | bigint | no | FK `suppliers` |
| name | varchar(150) | no | |
| code | varchar(50) | yes | Farm code used by the slaughterhouse |
| city, state | varchar | yes | State is the two-letter UF |

### batches

One truck load from a farm. Holds the transport data and the slaughter times (pre-slaughter tab of
the action plan).

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| number | varchar(30) | no | Batch number, unique |
| farm_id | bigint | no | FK `farms` |
| gta | varchar(50) | no | Animal transit document (GTA) |
| batch_date | date | no | |
| technical_manager_id, inspector_id | bigint | yes | FK `users` |
| load_size | integer | no | Animals in the load (carrada) |
| sample_size | integer | yes | *calc* Cochran with finite correction (RN23) |
| load_number, loading_number | varchar(30) | yes | |
| truck_plate, driver | varchar | yes | |
| departure_time, arrival_time, unloading_time | timestamptz | yes | |
| travel_time_minutes | integer | yes | |
| transport_notes | text | yes | Free notes of the transport phase (RF30) |
| slaughter_start, slaughter_end | timestamptz | yes | RF09 |
| status | varchar(30) | no | `RECEIVED` → `IN_SLAUGHTER` → `GRADED` → `REPORT_ISSUED`; a correction goes through `UNDER_REVIEW` (RN08) |
| created_at | timestamptz | no | |

### reception_inspections

Counts of problems seen when the batch arrives (RF07). One per batch.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| batch_id | bigint | no | FK `batches`, unique |
| fractures, bruises, recumbent, prolapse, dead, wounds, vesicles, other | integer | no | Number of animals, default 0 |
| notes | text | yes | |

### resting_pens

Resting pens before slaughter (RF08). One per batch.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| batch_id | bigint | no | FK `batches`, unique |
| handling_method | varchar(30) | yes | `ELECTRIC_PROD`, `BOARDS`, `PADDLES`, `OTHER` |
| pen_count | integer | yes | |
| density | double | yes | *calc* animals per pen (RN15) |
| sprinkling | boolean | yes | |
| water_diet_hours | double | yes | |
| pre_slaughter_handling | varchar(255) | yes | |

### stunnings

Stunning setup of the batch (RF24). One per batch. Not used in the grading formulas.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| batch_id | bigint | no | FK `batches`, unique |
| box_area | double | yes | |
| structure_type | varchar(100) | yes | |
| method | varchar(30) | yes | `ELECTRONARCOSIS`, `ELECTROCUTION` |
| voltage | double | yes | |
| notes | text | yes | Free notes of the slaughter phase (RF30) |

### pigs

Animals marked for the sample (RF10). Only these are graded.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| batch_id | bigint | no | FK `batches` |
| number | integer | no | Sequence in the sample, unique per batch |
| live_weight_kg | double | yes | |
| body_score | integer | yes | |
| sow | boolean | no | Matriz |

### bleedings

Bleeding of each marked animal (RF25). Not used in the grading formulas.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| pig_id | bigint | no | FK `pigs`, unique |
| attempts | integer | yes | |
| time_to_bleeding_sec, bleeding_time_sec | integer | yes | |
| occurrence | integer | yes | Occurrence code 1 to 4 |

### carcasses

Measurements and indicators of a graded carcass (RF11, RF12). One per pig.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| pig_id | bigint | no | FK `pigs`, unique |
| hot_weight_kg | double | yes | Hot left half carcass (PCQ) |
| temperature_c, weighing_date | | yes | |
| chilled_weight_kg | double | yes | Chilled left half carcass |
| length_to_atlas_cm, length_to_first_rib_cm | double | yes | |
| muscle_score | integer | yes | Conformation 1 to 5 |
| backfat_first_rib_mm, backfat_last_rib_mm, backfat_lumbar_mm | double | yes | Backfat thickness (ET) |
| backfat_length_cm | double | yes | |
| muscle_depth_mm | double | yes | PM |
| fat_area_cm2, loin_eye_area_cm2 | double | yes | |
| medial_length_cm, lateral_length_cm | double | yes | Backfat strip lengths, recorded only |
| section_diameter_cm | double | yes | |
| average_backfat_mm | double | yes | *calc* GM, mean of the three ET |
| carcass_yield_pct | double | yes | *calc* |
| total_carcass_kg | double | yes | *calc* hot half × 2.05 |
| chilling_loss_pct | double | yes | *calc* |
| lean_meat_yield_pct | double | yes | *calc* RCMR |
| chilled_lean_meat_kg | double | yes | *calc* QCR |
| lean_to_fat_ratio | double | yes | *calc* |
| formula_version_id | bigint | yes | FK `formula_versions` used in the calculation |

### meat_qualities

Meat quality and class (RF13, RF15). One per carcass.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| carcass_id | bigint | no | FK `carcasses`, unique |
| ph_initial, ph_final | double | yes | |
| delta_ph | double | yes | *calc* |
| color_l, color_a, color_b | double | yes | CIELab |
| hue_degrees | double | yes | *calc* arctan(b/a) in degrees |
| chroma | double | yes | *calc* √(a² + b²) |
| marbling | integer | yes | |
| sample_initial_weight_g, sample_final_weight_g | double | yes | Drip loss sample |
| water_loss_pct | double | yes | *calc* |
| meat_class | varchar(30) | yes | *calc* `PREMIUM`, `PSE`, `DFD`, `RN`, `UNCLASSIFIED` |

### carcass_inspections

Final veterinary inspection of a carcass (RF14). One per carcass.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| carcass_id | bigint | no | FK `carcasses`, unique |
| viscera_condemned, carcass_condemned | boolean | no | |
| reason | varchar(255) | yes | |
| left_side, right_side | varchar(255) | yes | Findings per side |
| destination | varchar(30) | yes | `RELEASED`, `CONDITIONAL_USE`, `CONDEMNED` |
| veterinarian_id | bigint | yes | FK `users` |
| final_notes | text | yes | Free final notes (RF30) |

### organ_inspections

Findings per organ of a carcass (RF26). Zero or more per carcass.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| carcass_id | bigint | no | FK `carcasses` |
| organ_code | integer | no | FK `organs` |
| pathology_id | bigint | yes | FK `pathologies`; empty means no finding |

### lesions

Lesions found on a carcass. Zero or more per carcass.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| carcass_id | bigint | no | FK `carcasses` |
| type | varchar(100) | no | |
| region | varchar(100) | yes | |
| possible_cause | varchar(255) | yes | |

### condemnations

Condemned kilos per pathology and organ (RF31, RF32), the source of the monthly and annual
condemnation report. Linked to the batch, and to an animal when it was one of the sample.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| batch_id | bigint | no | FK `batches` |
| pig_id | bigint | yes | FK `pigs` |
| pathology_id | bigint | no | FK `pathologies` |
| organ_code | integer | no | FK `organs` |
| condemnation_date | date | no | |
| weight_kg | double | no | Condemned kilos |
| notes | text | yes | |
| veterinarian_id | bigint | yes | FK `users` |

### pathologies and organs

Reference lists of the slaughterhouse condemnation spreadsheet (SRS Annex A), loaded by
`V2__reference_data.sql`. Descriptions are in Portuguese because they are shown as they are.

| Table | Columns | Content |
| --- | --- | --- |
| `pathologies` | id, code (unique), description, active | Codes 1 to 39; the administrator can deactivate or add (RF28) |
| `organs` | code (PK), description | Codes 40 to 48: head, tongue, lungs, heart, kidneys, liver, intestine, spleen, stomach |

### formula_versions

Coefficients of the grading formulas and thresholds of the meat classes, versioned (RF21, RN11).

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| coefficients | jsonb | no | RCMR and QCR coefficients and the total carcass factor |
| quality_ranges | jsonb | no | pH, L and water loss limits of Premium, PSE, DFD and RN |
| valid_from | timestamptz | no | |
| valid_to | timestamptz | yes | Empty for the current version |

### sampling_parameters

Parameters of the sample size formula (RF38). The latest `valid_from` is used.

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| confidence | double | no | 0.95 |
| margin_of_error | double | no | 0.10 |
| proportion | double | no | 0.5 |
| valid_from | timestamptz | no | |

### inspection_reports

Versions of the PDF report of a batch (RF17). A correction after validation creates a new version
with a justification (RN08).

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| batch_id | bigint | no | FK `batches` |
| version | integer | no | Unique per batch |
| pdf_path | varchar(255) | yes | Where the PDF is stored |
| veterinarian_id | bigint | no | FK `users`, who signed |
| issued_at | timestamptz | no | |
| justification | text | yes | Required from version 2 on |

### audit_logs

Audit trail of creates, updates and deletes (RF22).

| Column | Type | Null | Description |
| --- | --- | --- | --- |
| id | bigint | no | PK |
| user_id | bigint | yes | FK `users`; empty for system actions |
| entity | varchar(100) | no | Entity name |
| entity_id | bigint | yes | |
| action | varchar(30) | no | `CREATE`, `UPDATE`, `DELETE` |
| old_value, new_value | text | yes | JSON of the record before and after |
| occurred_at | timestamptz | no | |

## Indexes

Besides the primary keys and the unique constraints above:

| Index | Purpose |
| --- | --- |
| `idx_farms_supplier` | Farms of a supplier |
| `idx_batches_farm`, `idx_batches_date` | Batch filters by producer and period (dashboard, reports) |
| `idx_organ_inspections_carcass`, `idx_lesions_carcass` | Inspection of a carcass |
| `idx_condemnations_batch`, `idx_condemnations_date` | Monthly and annual condemnation report |
| `idx_audit_logs_entity` | History of one record |

## Planned changes

These are not in the database yet. Each will come as a new Flyway migration with the module that
needs it.

| Change | Why | Requirement |
| --- | --- | --- |
| New table `password_reset_tokens` (user_id, token hash, expires_at, used_at) | Password recovery by e-mail | RF03 |
| New columns in `batches`: `sample_justification` text, `validated_at`, `validated_by` | Validating a batch with fewer animals than the sample needs a justification, and the validation must record who and when | RN24, RF16 |
| Producer feedback (poor, good, excellent): criteria table or columns in `formula_versions`, and the rating stored per batch | Depends on the criteria the veterinarian will define; today the API answers `PENDING_CRITERIA` | RF37 |
| `CHECK` constraints on enum columns and on ranges (muscle score 1 to 5, bleeding occurrence 1 to 4) | Defense in depth; the API already validates them | — |
