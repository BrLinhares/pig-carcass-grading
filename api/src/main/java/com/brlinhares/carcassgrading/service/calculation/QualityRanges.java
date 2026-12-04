package com.brlinhares.carcassgrading.service.calculation;

/**
 * Thresholds of the meat quality classes (SRS 5.2), configurable per formula version (RN05).
 * Water loss thresholds are in percent.
 */
public record QualityRanges(
        double premiumMinPhInitial,
        double premiumMaxPhFinal,
        double premiumMinL,
        double premiumMaxL,
        double premiumMaxWaterLoss,
        double pseMaxPhInitial,
        double pseMaxPhFinal,
        double pseMinL,
        double pseMinWaterLoss,
        double dfdMinPhFinal,
        double dfdMaxL,
        double dfdMaxWaterLoss,
        double rnMaxPhFinal,
        double rnMinWaterLoss) {

    public static QualityRanges defaults() {
        return new QualityRanges(
                5.8, 6.0, 43, 49, 5,
                5.8, 5.6, 50, 5,
                6.0, 42, 5,
                5.4, 5);
    }
}
