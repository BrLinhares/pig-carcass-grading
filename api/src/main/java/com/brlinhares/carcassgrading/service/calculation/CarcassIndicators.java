package com.brlinhares.carcassgrading.service.calculation;

/** Indicators calculated by the system, never typed in (RN04). Null when an input is missing. */
public record CarcassIndicators(
        Double averageBackfatMm,
        Double carcassYieldPct,
        Double totalCarcassKg,
        Double chillingLossPct,
        Double leanMeatYieldPct,
        Double chilledLeanMeatKg,
        Double leanToFatRatio) {
}
