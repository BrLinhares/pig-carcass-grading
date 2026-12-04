package com.brlinhares.carcassgrading.service.calculation;

import com.brlinhares.carcassgrading.model.MeatClass;
import org.springframework.stereotype.Component;

/**
 * Meat quality calculations and classification (SRS 5.2). The first rule that matches wins:
 * Premium, PSE, DFD, RN; otherwise the meat is unclassified and flagged for review (RN10).
 * PSE, DFD and RN are fit for consumption, only of lower quality; none of them means condemnation.
 */
@Component
public class MeatQualityClassifier {

    public MeatQualityResult evaluate(Double phInitial, Double phFinal, Double colorL, Double colorA,
                                      Double colorB, Double sampleInitialWeight, Double sampleFinalWeight,
                                      QualityRanges r) {
        Double deltaPh = (phInitial != null && phFinal != null)
                ? CarcassCalculator.round(Math.abs(phFinal - phInitial), 2) : null;
        Double hue = (colorA != null && colorB != null)
                ? CarcassCalculator.round(Math.toDegrees(Math.atan2(colorB, colorA)), 2) : null;
        Double chroma = (colorA != null && colorB != null)
                ? CarcassCalculator.round(Math.hypot(colorA, colorB), 2) : null;
        Double waterLoss = waterLossPct(sampleInitialWeight, sampleFinalWeight);

        MeatClass meatClass = classify(phInitial, phFinal, colorL, waterLoss, r);
        return new MeatQualityResult(deltaPh, hue, chroma, waterLoss, meatClass);
    }

    /** Water loss (%) = (1 - final weight / initial weight) * 100 (RN16). */
    public Double waterLossPct(Double initialWeight, Double finalWeight) {
        if (initialWeight == null || finalWeight == null || initialWeight <= 0) {
            return null;
        }
        return CarcassCalculator.round((1 - finalWeight / initialWeight) * 100, 2);
    }

    public MeatClass classify(Double phInitial, Double phFinal, Double l, Double waterLoss, QualityRanges r) {
        if (phFinal == null || waterLoss == null) {
            return MeatClass.UNCLASSIFIED;
        }
        if (phInitial != null && l != null
                && phInitial > r.premiumMinPhInitial()
                && phFinal < r.premiumMaxPhFinal()
                && l >= r.premiumMinL() && l <= r.premiumMaxL()
                && waterLoss < r.premiumMaxWaterLoss()) {
            return MeatClass.PREMIUM;
        }
        if (phInitial != null && l != null
                && phInitial < r.pseMaxPhInitial()
                && phFinal < r.pseMaxPhFinal()
                && l > r.pseMinL()
                && waterLoss > r.pseMinWaterLoss()) {
            return MeatClass.PSE;
        }
        if (l != null
                && phFinal > r.dfdMinPhFinal()
                && l < r.dfdMaxL()
                && waterLoss < r.dfdMaxWaterLoss()) {
            return MeatClass.DFD;
        }
        if (phFinal < r.rnMaxPhFinal() && waterLoss > r.rnMinWaterLoss()) {
            return MeatClass.RN;
        }
        return MeatClass.UNCLASSIFIED;
    }
}
