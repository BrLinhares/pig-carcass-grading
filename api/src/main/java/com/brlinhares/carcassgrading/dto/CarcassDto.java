package com.brlinhares.carcassgrading.dto;

import com.brlinhares.carcassgrading.model.Carcass;
import com.brlinhares.carcassgrading.model.MeatClass;
import com.brlinhares.carcassgrading.model.MeatQuality;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public final class CarcassDto {

    private CarcassDto() {
    }

    /**
     * Weights and measurements of one carcass (RF11, RF27). Weights are of the left half carcass.
     * Values outside the RN03 ranges are rejected unless {@code confirmOutOfRange} is true.
     */
    public record Request(
            @Positive Double hotWeightKg,
            Double temperatureC,
            LocalDate weighingDate,
            @Positive Double chilledWeightKg,
            @Positive Double lengthToAtlasCm,
            @Positive Double lengthToFirstRibCm,
            @Min(1) @Max(5) Integer muscleScore,
            @Positive Double backfatFirstRibMm,
            @Positive Double backfatLastRibMm,
            @Positive Double backfatLumbarMm,
            @Positive Double backfatLengthCm,
            @Positive Double muscleDepthMm,
            @Positive Double fatAreaCm2,
            @Positive Double loinEyeAreaCm2,
            @Positive Double medialLengthCm,
            @Positive Double lateralLengthCm,
            @Positive Double sectionDiameterCm,
            boolean confirmOutOfRange) {
    }

    public record Response(
            Long id, Long pigId, Integer pigNumber,
            Double hotWeightKg, Double temperatureC, LocalDate weighingDate, Double chilledWeightKg,
            Double lengthToAtlasCm, Double lengthToFirstRibCm, Integer muscleScore,
            Double backfatFirstRibMm, Double backfatLastRibMm, Double backfatLumbarMm, Double backfatLengthCm,
            Double muscleDepthMm, Double fatAreaCm2, Double loinEyeAreaCm2, Double medialLengthCm,
            Double lateralLengthCm, Double sectionDiameterCm,
            Double averageBackfatMm, Double carcassYieldPct, Double totalCarcassKg, Double chillingLossPct,
            Double leanMeatYieldPct, Double chilledLeanMeatKg, Double leanToFatRatio, Long formulaVersionId) {

        public static Response of(Carcass c) {
            return new Response(c.getId(), c.getPig().getId(), c.getPig().getNumber(),
                    c.getHotWeightKg(), c.getTemperatureC(), c.getWeighingDate(), c.getChilledWeightKg(),
                    c.getLengthToAtlasCm(), c.getLengthToFirstRibCm(), c.getMuscleScore(),
                    c.getBackfatFirstRibMm(), c.getBackfatLastRibMm(), c.getBackfatLumbarMm(),
                    c.getBackfatLengthCm(), c.getMuscleDepthMm(), c.getFatAreaCm2(), c.getLoinEyeAreaCm2(),
                    c.getMedialLengthCm(), c.getLateralLengthCm(), c.getSectionDiameterCm(),
                    c.getAverageBackfatMm(), c.getCarcassYieldPct(), c.getTotalCarcassKg(),
                    c.getChillingLossPct(), c.getLeanMeatYieldPct(), c.getChilledLeanMeatKg(),
                    c.getLeanToFatRatio(), c.getFormulaVersion() == null ? null : c.getFormulaVersion().getId());
        }
    }

    /** Meat quality measurements (RF15). Sample weights in grams. */
    public record QualityRequest(
            Double phInitial,
            Double phFinal,
            Double colorL,
            Double colorA,
            Double colorB,
            @Min(1) @Max(5) Integer marbling,
            @Positive Double sampleInitialWeightG,
            @Positive Double sampleFinalWeightG) {
    }

    /** {@code needsReview} flags unclassified meat for the veterinarian (RN10). */
    public record QualityResponse(
            Long id, Long carcassId, Double phInitial, Double phFinal, Double deltaPh, Double colorL,
            Double colorA, Double colorB, Double hueDegrees, Double chroma, Integer marbling,
            Double sampleInitialWeightG, Double sampleFinalWeightG, Double waterLossPct, MeatClass meatClass,
            boolean needsReview) {

        public static QualityResponse of(MeatQuality q) {
            return new QualityResponse(q.getId(), q.getCarcass().getId(), q.getPhInitial(), q.getPhFinal(),
                    q.getDeltaPh(), q.getColorL(), q.getColorA(), q.getColorB(), q.getHueDegrees(), q.getChroma(),
                    q.getMarbling(), q.getSampleInitialWeightG(), q.getSampleFinalWeightG(), q.getWaterLossPct(),
                    q.getMeatClass(), q.getMeatClass() == MeatClass.UNCLASSIFIED);
        }
    }
}
