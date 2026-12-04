package com.brlinhares.carcassgrading.service.calculation;

/**
 * Inputs for the yield calculations. All weights are of the LEFT HALF carcass (SRS 5.1),
 * except the live weight. Any value may be null when it has not been measured yet.
 */
public record CarcassMeasurements(
        Double liveWeightKg,
        Double hotWeightKg,
        Double chilledWeightKg,
        Double backfatFirstRibMm,
        Double backfatLastRibMm,
        Double backfatLumbarMm,
        Double muscleDepthMm,
        Double loinEyeAreaCm2,
        Double fatAreaCm2) {
}
