package com.brlinhares.carcassgrading.service.calculation;

import org.springframework.stereotype.Component;

/** Yield and grading indicators of SRS section 5.1. Pure functions, no database access. */
@Component
public class CarcassCalculator {

    public CarcassIndicators calculate(CarcassMeasurements m, FormulaCoefficients c) {
        Double gm = averageBackfat(m.backfatFirstRibMm(), m.backfatLastRibMm(), m.backfatLumbarMm());
        Double pm = m.muscleDepthMm();

        Double carcassYield = (m.hotWeightKg() != null && m.liveWeightKg() != null && m.liveWeightKg() > 0)
                ? round(m.hotWeightKg() / m.liveWeightKg() * 100, 2) : null;

        Double totalCarcass = m.hotWeightKg() != null
                ? round(m.hotWeightKg() * c.totalCarcassFactor(), 2) : null;

        Double chillingLoss = (m.hotWeightKg() != null && m.chilledWeightKg() != null && m.hotWeightKg() > 0)
                ? round((1 - m.chilledWeightKg() / m.hotWeightKg()) * 100, 2) : null;

        Double rcmr = (gm != null && pm != null && m.chilledWeightKg() != null)
                ? round(c.rcmrIntercept() + c.rcmrFat() * gm + c.rcmrMuscle() * pm
                        + c.rcmrWeight() * m.chilledWeightKg(), 2) : null;

        Double qcr = (gm != null && pm != null && m.hotWeightKg() != null)
                ? round(c.qcrIntercept() + c.qcrFat() * gm + c.qcrMuscle() * pm
                        + c.qcrWeight() * m.hotWeightKg(), 2) : null;

        Double leanToFat = (m.loinEyeAreaCm2() != null && m.fatAreaCm2() != null && m.fatAreaCm2() > 0)
                ? round(m.loinEyeAreaCm2() / m.fatAreaCm2(), 2) : null;

        return new CarcassIndicators(gm, carcassYield, totalCarcass, chillingLoss, rcmr, qcr, leanToFat);
    }

    /** Average backfat (GM): mean of the three backfat thicknesses. */
    public Double averageBackfat(Double firstRib, Double lastRib, Double lumbar) {
        if (firstRib == null || lastRib == null || lumbar == null) {
            return null;
        }
        return round((firstRib + lastRib + lumbar) / 3, 2);
    }

    static double round(double value, int places) {
        double factor = Math.pow(10, places);
        return Math.round(value * factor) / factor;
    }
}
