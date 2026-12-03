package com.brlinhares.carcassgrading.service.calculation;

/**
 * Coefficients of the yield formulas (SRS section 5.1). Stored per formula version so that
 * changing a coefficient never recalculates batches that were already validated (RN11).
 *
 * <pre>
 * RCMR (%)  = rcmrIntercept + rcmrFat * GM + rcmrMuscle * PM + rcmrWeight * chilled half-carcass weight
 * QCR  (kg) = qcrIntercept  + qcrFat  * GM + qcrMuscle  * PM + qcrWeight  * hot half-carcass weight
 * total carcass (kg) = hot half-carcass weight * totalCarcassFactor
 * </pre>
 */
public record FormulaCoefficients(
        double rcmrIntercept,
        double rcmrFat,
        double rcmrMuscle,
        double rcmrWeight,
        double qcrIntercept,
        double qcrFat,
        double qcrMuscle,
        double qcrWeight,
        double totalCarcassFactor) {

    /** Values from the abattoir's corrected classification spreadsheet (approved 2026-11-30). */
    public static FormulaCoefficients defaults() {
        return new FormulaCoefficients(65.92, -0.685, 0.094, -0.026, 7.38, -0.48, 0.059, 0.525, 2.05);
    }
}
