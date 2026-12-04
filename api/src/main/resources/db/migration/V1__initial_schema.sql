-- Initial schema of the pig carcass grading system (SRS section 8).
-- Weights of carcasses are of the left half carcass.

CREATE TABLE suppliers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    legal_name VARCHAR(200) NOT NULL,
    tax_id VARCHAR(18) NOT NULL UNIQUE,
    address VARCHAR(255),
    phone VARCHAR(30),
    email VARCHAR(150),
    active BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL,
    crmv VARCHAR(30),
    supplier_id BIGINT REFERENCES suppliers (id),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE farms (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    supplier_id BIGINT NOT NULL REFERENCES suppliers (id),
    name VARCHAR(150) NOT NULL,
    code VARCHAR(50),
    city VARCHAR(100),
    state VARCHAR(2)
);

CREATE TABLE formula_versions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    coefficients JSONB NOT NULL,
    quality_ranges JSONB NOT NULL,
    valid_from TIMESTAMPTZ NOT NULL,
    valid_to TIMESTAMPTZ
);

CREATE TABLE sampling_parameters (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    confidence DOUBLE PRECISION NOT NULL,
    margin_of_error DOUBLE PRECISION NOT NULL,
    proportion DOUBLE PRECISION NOT NULL,
    valid_from TIMESTAMPTZ NOT NULL
);

CREATE TABLE batches (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    number VARCHAR(30) NOT NULL UNIQUE,
    farm_id BIGINT NOT NULL REFERENCES farms (id),
    gta VARCHAR(50) NOT NULL,
    batch_date DATE NOT NULL,
    technical_manager_id BIGINT REFERENCES users (id),
    inspector_id BIGINT REFERENCES users (id),
    load_size INTEGER NOT NULL,
    sample_size INTEGER,
    load_number VARCHAR(30),
    truck_plate VARCHAR(10),
    driver VARCHAR(150),
    departure_time TIMESTAMPTZ,
    arrival_time TIMESTAMPTZ,
    loading_number VARCHAR(30),
    unloading_time TIMESTAMPTZ,
    travel_time_minutes INTEGER,
    transport_notes TEXT,
    slaughter_start TIMESTAMPTZ,
    slaughter_end TIMESTAMPTZ,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE reception_inspections (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id BIGINT NOT NULL UNIQUE REFERENCES batches (id),
    fractures INTEGER NOT NULL DEFAULT 0,
    bruises INTEGER NOT NULL DEFAULT 0,
    recumbent INTEGER NOT NULL DEFAULT 0,
    prolapse INTEGER NOT NULL DEFAULT 0,
    dead INTEGER NOT NULL DEFAULT 0,
    wounds INTEGER NOT NULL DEFAULT 0,
    vesicles INTEGER NOT NULL DEFAULT 0,
    other INTEGER NOT NULL DEFAULT 0,
    notes TEXT
);

CREATE TABLE resting_pens (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id BIGINT NOT NULL UNIQUE REFERENCES batches (id),
    handling_method VARCHAR(30),
    pen_count INTEGER,
    density DOUBLE PRECISION,
    sprinkling BOOLEAN,
    water_diet_hours DOUBLE PRECISION,
    pre_slaughter_handling VARCHAR(255)
);

CREATE TABLE stunnings (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id BIGINT NOT NULL UNIQUE REFERENCES batches (id),
    box_area DOUBLE PRECISION,
    structure_type VARCHAR(100),
    method VARCHAR(30),
    voltage DOUBLE PRECISION,
    notes TEXT
);

CREATE TABLE pigs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id BIGINT NOT NULL REFERENCES batches (id),
    number INTEGER NOT NULL,
    live_weight_kg DOUBLE PRECISION,
    body_score INTEGER,
    sow BOOLEAN NOT NULL DEFAULT false,
    UNIQUE (batch_id, number)
);

CREATE TABLE bleedings (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pig_id BIGINT NOT NULL UNIQUE REFERENCES pigs (id),
    attempts INTEGER,
    time_to_bleeding_sec INTEGER,
    bleeding_time_sec INTEGER,
    occurrence INTEGER
);

CREATE TABLE carcasses (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pig_id BIGINT NOT NULL UNIQUE REFERENCES pigs (id),
    hot_weight_kg DOUBLE PRECISION,
    temperature_c DOUBLE PRECISION,
    weighing_date DATE,
    chilled_weight_kg DOUBLE PRECISION,
    length_to_atlas_cm DOUBLE PRECISION,
    length_to_first_rib_cm DOUBLE PRECISION,
    muscle_score INTEGER,
    backfat_first_rib_mm DOUBLE PRECISION,
    backfat_last_rib_mm DOUBLE PRECISION,
    backfat_lumbar_mm DOUBLE PRECISION,
    backfat_length_cm DOUBLE PRECISION,
    muscle_depth_mm DOUBLE PRECISION,
    fat_area_cm2 DOUBLE PRECISION,
    loin_eye_area_cm2 DOUBLE PRECISION,
    medial_length_cm DOUBLE PRECISION,
    lateral_length_cm DOUBLE PRECISION,
    section_diameter_cm DOUBLE PRECISION,
    average_backfat_mm DOUBLE PRECISION,
    carcass_yield_pct DOUBLE PRECISION,
    total_carcass_kg DOUBLE PRECISION,
    chilling_loss_pct DOUBLE PRECISION,
    lean_meat_yield_pct DOUBLE PRECISION,
    chilled_lean_meat_kg DOUBLE PRECISION,
    lean_to_fat_ratio DOUBLE PRECISION,
    formula_version_id BIGINT REFERENCES formula_versions (id)
);

CREATE TABLE carcass_inspections (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carcass_id BIGINT NOT NULL UNIQUE REFERENCES carcasses (id),
    viscera_condemned BOOLEAN NOT NULL DEFAULT false,
    carcass_condemned BOOLEAN NOT NULL DEFAULT false,
    reason VARCHAR(255),
    left_side VARCHAR(255),
    right_side VARCHAR(255),
    destination VARCHAR(30),
    veterinarian_id BIGINT REFERENCES users (id),
    final_notes TEXT
);

CREATE TABLE pathologies (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code INTEGER NOT NULL UNIQUE,
    description VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE organs (
    code INTEGER PRIMARY KEY,
    description VARCHAR(100) NOT NULL
);

CREATE TABLE organ_inspections (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carcass_id BIGINT NOT NULL REFERENCES carcasses (id),
    organ_code INTEGER NOT NULL REFERENCES organs (code),
    pathology_id BIGINT REFERENCES pathologies (id)
);

CREATE TABLE meat_qualities (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carcass_id BIGINT NOT NULL UNIQUE REFERENCES carcasses (id),
    ph_initial DOUBLE PRECISION,
    ph_final DOUBLE PRECISION,
    delta_ph DOUBLE PRECISION,
    color_l DOUBLE PRECISION,
    color_a DOUBLE PRECISION,
    color_b DOUBLE PRECISION,
    hue_degrees DOUBLE PRECISION,
    chroma DOUBLE PRECISION,
    marbling INTEGER,
    sample_initial_weight_g DOUBLE PRECISION,
    sample_final_weight_g DOUBLE PRECISION,
    water_loss_pct DOUBLE PRECISION,
    meat_class VARCHAR(30)
);

CREATE TABLE lesions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carcass_id BIGINT NOT NULL REFERENCES carcasses (id),
    type VARCHAR(100) NOT NULL,
    region VARCHAR(100),
    possible_cause VARCHAR(255)
);

CREATE TABLE condemnations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id BIGINT NOT NULL REFERENCES batches (id),
    pig_id BIGINT REFERENCES pigs (id),
    pathology_id BIGINT NOT NULL REFERENCES pathologies (id),
    organ_code INTEGER NOT NULL REFERENCES organs (code),
    condemnation_date DATE NOT NULL,
    weight_kg DOUBLE PRECISION NOT NULL,
    notes TEXT,
    veterinarian_id BIGINT REFERENCES users (id)
);

CREATE TABLE inspection_reports (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id BIGINT NOT NULL REFERENCES batches (id),
    version INTEGER NOT NULL,
    pdf_path VARCHAR(255),
    veterinarian_id BIGINT NOT NULL REFERENCES users (id),
    issued_at TIMESTAMPTZ NOT NULL,
    justification TEXT,
    UNIQUE (batch_id, version)
);

CREATE TABLE audit_logs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT REFERENCES users (id),
    entity VARCHAR(100) NOT NULL,
    entity_id BIGINT,
    action VARCHAR(30) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_farms_supplier ON farms (supplier_id);
CREATE INDEX idx_batches_farm ON batches (farm_id);
CREATE INDEX idx_batches_date ON batches (batch_date);
CREATE INDEX idx_organ_inspections_carcass ON organ_inspections (carcass_id);
CREATE INDEX idx_lesions_carcass ON lesions (carcass_id);
CREATE INDEX idx_condemnations_batch ON condemnations (batch_id);
CREATE INDEX idx_condemnations_date ON condemnations (condemnation_date);
CREATE INDEX idx_audit_logs_entity ON audit_logs (entity, entity_id);
