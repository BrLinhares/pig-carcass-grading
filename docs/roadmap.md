# Roadmap

## Done in the initial structure

- Monorepo with `api/`, `web/`, `docs/`, Docker Compose and CI.
- Database schema for all entities of the SRS, with reference data (pathologies, organs, formula
  version, sampling parameters).
- Login with JWT, roles checked on every route, first administrator from environment variables.
- Users (RF04), suppliers and farms (RF05).
- Batch reception with transport (RF06), inspection at reception (RF07), resting pens with density
  (RF08, RN15), start and end of slaughter (RF09).
- Sample size and suggested animals (RF35, RN23), marked animals (RF10, RN02).
- Carcass measurements with the calculated indicators (RF11, RF12, RF27 in part, RN03, RN04).
- Meat quality and class (RF13, RF15, RN05, RN10, RN16).
- Audit trail of creates and updates (RF22).
- Producer area with the batch list (RF36, RN26); feedback shows "criteria pending".
- Web screens: login, dashboard (placeholder), suppliers, batch reception with sample, grading line,
  producer batches, manual (placeholder).

## Next

- Stunning and bleeding (RF24, RF25, RN17 alert).
- Viscera and carcass inspection, lesions and condemnations (RF14, RF26, RF31, RF32, RN06, RN18,
  RN19, RN22).
- Batch validation, corrections and versioned PDF report (RF16, RF17, RN07 to RN09, RN24).
- Dashboard indicators and charts (RF18, RF19, RF34).
- Analysis and condemnation reports in PDF and Excel (RF20, RF33).
- Parameter screens: formula versions, pathologies, sampling (RF21, RF28, RF38).
- Individual animal view (RF29) and free notes per phase (RF30).
- Password recovery by e-mail (RF03) and user manual content (RF23).

## Pending decision

- **Producer feedback criteria (RF37):** what makes a batch poor, good or excellent. Brunno will
  define them with the veterinarian. Candidates: share of Premium meat, condemnation rate and
  average RCMR. Until then the API returns `rating: null` and `status: PENDING_CRITERIA`.
