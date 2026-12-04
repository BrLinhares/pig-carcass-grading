-- Reference data: pathology codes 1-39 and organ codes 40-48 (SRS Annex A),
-- the initial formula version (SRS 5.1 and 5.2) and the sampling parameters (SRS 5.3).
-- Descriptions are in Portuguese because they are shown to users as they are.

INSERT INTO pathologies (code, description) VALUES
    (1, 'Abscesso'),
    (2, 'Adenite'),
    (3, 'Aspiração de sangue'),
    (4, 'Aspiração gástrica'),
    (5, 'Aderência'),
    (6, 'Aspecto repugnante'),
    (7, 'Atrofia'),
    (8, 'Bronquite'),
    (9, 'Brucelose'),
    (10, 'Cálculo'),
    (11, 'Cirrose'),
    (12, 'Cisticercose'),
    (13, 'Congestão'),
    (14, 'Contaminação'),
    (15, 'Enterite'),
    (16, 'Enfisema'),
    (17, 'Edema'),
    (18, 'Esofagostomose'),
    (19, 'Esteatose'),
    (20, 'Esplenomegalia'),
    (21, 'Gastrite'),
    (22, 'Hidatidose'),
    (23, 'Hepatite'),
    (24, 'Isquemia'),
    (25, 'Nefrite'),
    (26, 'Neoplasia'),
    (27, 'Paraqueratose'),
    (28, 'Pericardite'),
    (29, 'Perihepatite'),
    (30, 'Pleurisia'),
    (31, 'Pneumonia'),
    (32, 'Petéquias hemorrágicas'),
    (33, 'Peritonite'),
    (34, 'Cisto urinário'),
    (35, 'Telangiectasia'),
    (36, 'Tuberculose'),
    (37, 'Úlcera'),
    (38, 'Parasitose'),
    (39, 'Outros');

INSERT INTO organs (code, description) VALUES
    (40, 'Cabeça'),
    (41, 'Língua'),
    (42, 'Pulmões'),
    (43, 'Coração'),
    (44, 'Rins'),
    (45, 'Fígado'),
    (46, 'Intestino'),
    (47, 'Baço'),
    (48, 'Estômago');

INSERT INTO formula_versions (coefficients, quality_ranges, valid_from) VALUES (
    '{"rcmrIntercept": 65.92, "rcmrFat": -0.685, "rcmrMuscle": 0.094, "rcmrWeight": -0.026,
      "qcrIntercept": 7.38, "qcrFat": -0.48, "qcrMuscle": 0.059, "qcrWeight": 0.525,
      "totalCarcassFactor": 2.05}',
    '{"premiumMinPhInitial": 5.8, "premiumMaxPhFinal": 6.0, "premiumMinL": 43, "premiumMaxL": 49,
      "premiumMaxWaterLoss": 5, "pseMaxPhInitial": 5.8, "pseMaxPhFinal": 5.6, "pseMinL": 50,
      "pseMinWaterLoss": 5, "dfdMinPhFinal": 6.0, "dfdMaxL": 42, "dfdMaxWaterLoss": 5,
      "rnMaxPhFinal": 5.4, "rnMinWaterLoss": 5}',
    TIMESTAMPTZ '2026-01-01 00:00:00+00'
);

INSERT INTO sampling_parameters (confidence, margin_of_error, proportion, valid_from)
VALUES (0.95, 0.10, 0.5, TIMESTAMPTZ '2026-01-01 00:00:00+00');
