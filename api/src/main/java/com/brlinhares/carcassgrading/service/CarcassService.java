package com.brlinhares.carcassgrading.service;

import com.brlinhares.carcassgrading.dto.CarcassDto;
import com.brlinhares.carcassgrading.exception.BusinessRuleException;
import com.brlinhares.carcassgrading.exception.NotFoundException;
import com.brlinhares.carcassgrading.model.AuditAction;
import com.brlinhares.carcassgrading.model.Carcass;
import com.brlinhares.carcassgrading.model.FormulaVersion;
import com.brlinhares.carcassgrading.model.MeatQuality;
import com.brlinhares.carcassgrading.model.Pig;
import com.brlinhares.carcassgrading.repository.CarcassRepository;
import com.brlinhares.carcassgrading.repository.FormulaVersionRepository;
import com.brlinhares.carcassgrading.repository.MeatQualityRepository;
import com.brlinhares.carcassgrading.repository.PigRepository;
import com.brlinhares.carcassgrading.service.calculation.CarcassCalculator;
import com.brlinhares.carcassgrading.service.calculation.CarcassIndicators;
import com.brlinhares.carcassgrading.service.calculation.CarcassMeasurements;
import com.brlinhares.carcassgrading.service.calculation.MeatQualityClassifier;
import com.brlinhares.carcassgrading.service.calculation.MeatQualityResult;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carcass grading (UC03) and meat quality (UC11). Every indicator is calculated here (RN04). */
@Service
@RequiredArgsConstructor
public class CarcassService {

    /** RN03 ranges: carcass weight 50-150 kg, backfat 5-50 mm, muscle depth 30-90 mm. */
    static final double MIN_CARCASS_KG = 50;
    static final double MAX_CARCASS_KG = 150;
    static final double MIN_BACKFAT_MM = 5;
    static final double MAX_BACKFAT_MM = 50;
    static final double MIN_MUSCLE_MM = 30;
    static final double MAX_MUSCLE_MM = 90;

    private final PigRepository pigs;
    private final CarcassRepository carcasses;
    private final MeatQualityRepository meatQualities;
    private final FormulaVersionRepository formulaVersions;
    private final CarcassCalculator calculator;
    private final MeatQualityClassifier classifier;
    private final BatchService batchService;
    private final AuditService audit;

    @Transactional
    public CarcassDto.Response saveMeasurements(Long pigId, CarcassDto.Request r) {
        Pig pig = pigs.findById(pigId).orElseThrow(() -> new NotFoundException("Pig", pigId));
        batchService.findEditable(pig.getBatch().getId());
        FormulaVersion formula = formulaInForce();

        if (!r.confirmOutOfRange()) {
            List<String> outOfRange = outOfRange(r, formula);
            if (!outOfRange.isEmpty()) {
                throw new BusinessRuleException("RN03",
                        "Valores fora da faixa esperada: " + String.join(", ", outOfRange)
                                + ". Confirme ou corrija.");
            }
        }

        Carcass carcass = carcasses.findByPigId(pigId).orElseGet(() -> {
            Carcass created = new Carcass();
            created.setPig(pig);
            return created;
        });
        CarcassDto.Response before = carcass.getId() == null ? null : CarcassDto.Response.of(carcass);

        carcass.setHotWeightKg(r.hotWeightKg());
        carcass.setTemperatureC(r.temperatureC());
        carcass.setWeighingDate(r.weighingDate());
        carcass.setChilledWeightKg(r.chilledWeightKg());
        carcass.setLengthToAtlasCm(r.lengthToAtlasCm());
        carcass.setLengthToFirstRibCm(r.lengthToFirstRibCm());
        carcass.setMuscleScore(r.muscleScore());
        carcass.setBackfatFirstRibMm(r.backfatFirstRibMm());
        carcass.setBackfatLastRibMm(r.backfatLastRibMm());
        carcass.setBackfatLumbarMm(r.backfatLumbarMm());
        carcass.setBackfatLengthCm(r.backfatLengthCm());
        carcass.setMuscleDepthMm(r.muscleDepthMm());
        carcass.setFatAreaCm2(r.fatAreaCm2());
        carcass.setLoinEyeAreaCm2(r.loinEyeAreaCm2());
        carcass.setMedialLengthCm(r.medialLengthCm());
        carcass.setLateralLengthCm(r.lateralLengthCm());
        carcass.setSectionDiameterCm(r.sectionDiameterCm());

        CarcassIndicators indicators = calculator.calculate(new CarcassMeasurements(
                pig.getLiveWeightKg(), r.hotWeightKg(), r.chilledWeightKg(), r.backfatFirstRibMm(),
                r.backfatLastRibMm(), r.backfatLumbarMm(), r.muscleDepthMm(), r.loinEyeAreaCm2(),
                r.fatAreaCm2()), formula.getCoefficients());
        carcass.setAverageBackfatMm(indicators.averageBackfatMm());
        carcass.setCarcassYieldPct(indicators.carcassYieldPct());
        carcass.setTotalCarcassKg(indicators.totalCarcassKg());
        carcass.setChillingLossPct(indicators.chillingLossPct());
        carcass.setLeanMeatYieldPct(indicators.leanMeatYieldPct());
        carcass.setChilledLeanMeatKg(indicators.chilledLeanMeatKg());
        carcass.setLeanToFatRatio(indicators.leanToFatRatio());
        carcass.setFormulaVersion(formula);

        CarcassDto.Response after = CarcassDto.Response.of(carcasses.save(carcass));
        audit.record("Carcass", carcass.getId(), before == null ? AuditAction.CREATE : AuditAction.UPDATE,
                before, after);
        return after;
    }

    @Transactional
    public CarcassDto.QualityResponse saveQuality(Long carcassId, CarcassDto.QualityRequest r) {
        Carcass carcass = carcasses.findById(carcassId).orElseThrow(() -> new NotFoundException("Carcass", carcassId));
        batchService.findEditable(carcass.getPig().getBatch().getId());
        FormulaVersion formula = carcass.getFormulaVersion() != null ? carcass.getFormulaVersion() : formulaInForce();

        MeatQuality quality = meatQualities.findByCarcassId(carcassId).orElseGet(() -> {
            MeatQuality created = new MeatQuality();
            created.setCarcass(carcass);
            return created;
        });
        CarcassDto.QualityResponse before = quality.getId() == null ? null : CarcassDto.QualityResponse.of(quality);

        MeatQualityResult result = classifier.evaluate(r.phInitial(), r.phFinal(), r.colorL(), r.colorA(),
                r.colorB(), r.sampleInitialWeightG(), r.sampleFinalWeightG(), formula.getQualityRanges());
        quality.setPhInitial(r.phInitial());
        quality.setPhFinal(r.phFinal());
        quality.setColorL(r.colorL());
        quality.setColorA(r.colorA());
        quality.setColorB(r.colorB());
        quality.setMarbling(r.marbling());
        quality.setSampleInitialWeightG(r.sampleInitialWeightG());
        quality.setSampleFinalWeightG(r.sampleFinalWeightG());
        quality.setDeltaPh(result.deltaPh());
        quality.setHueDegrees(result.hueDegrees());
        quality.setChroma(result.chroma());
        quality.setWaterLossPct(result.waterLossPct());
        quality.setMeatClass(result.meatClass());

        CarcassDto.QualityResponse after = CarcassDto.QualityResponse.of(meatQualities.save(quality));
        audit.record("MeatQuality", quality.getId(), before == null ? AuditAction.CREATE : AuditAction.UPDATE,
                before, after);
        return after;
    }

    private FormulaVersion formulaInForce() {
        return formulaVersions.findFirstByValidFromLessThanEqualOrderByValidFromDesc(OffsetDateTime.now())
                .orElseThrow(() -> new IllegalStateException("No formula version in force"));
    }

    /**
     * RN03. The hot weight typed in is of the left half carcass, so the range is checked on the
     * whole carcass (half weight times the total carcass factor).
     */
    private List<String> outOfRange(CarcassDto.Request r, FormulaVersion formula) {
        List<String> fields = new ArrayList<>();
        if (r.hotWeightKg() != null) {
            double whole = r.hotWeightKg() * formula.getCoefficients().totalCarcassFactor();
            if (whole < MIN_CARCASS_KG || whole > MAX_CARCASS_KG) {
                fields.add("peso da carcaça quente");
            }
        }
        checkRange(fields, r.backfatFirstRibMm(), MIN_BACKFAT_MM, MAX_BACKFAT_MM, "toucinho na 1ª costela");
        checkRange(fields, r.backfatLastRibMm(), MIN_BACKFAT_MM, MAX_BACKFAT_MM, "toucinho na última costela");
        checkRange(fields, r.backfatLumbarMm(), MIN_BACKFAT_MM, MAX_BACKFAT_MM, "toucinho na vértebra lombar");
        checkRange(fields, r.muscleDepthMm(), MIN_MUSCLE_MM, MAX_MUSCLE_MM, "profundidade do músculo");
        return fields;
    }

    private static void checkRange(List<String> fields, Double value, double min, double max, String label) {
        if (value != null && (value < min || value > max)) {
            fields.add(label);
        }
    }
}
