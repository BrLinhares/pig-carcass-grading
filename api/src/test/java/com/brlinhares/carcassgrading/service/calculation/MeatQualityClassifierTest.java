package com.brlinhares.carcassgrading.service.calculation;

import static org.assertj.core.api.Assertions.assertThat;

import com.brlinhares.carcassgrading.model.MeatClass;
import org.junit.jupiter.api.Test;

/** Test cases CT06 to CT11 of the SRS (section 12.2). */
class MeatQualityClassifierTest {

    private final MeatQualityClassifier classifier = new MeatQualityClassifier();
    private final QualityRanges ranges = QualityRanges.defaults();

    @Test
    void ct06Chroma() {
        MeatQualityResult r = classifier.evaluate(null, null, null, 8.0, 6.0, null, null, ranges);
        assertThat(r.chroma()).isEqualTo(10.0);
        assertThat(r.hueDegrees()).isEqualTo(36.87);
    }

    @Test
    void ct07Premium() {
        assertThat(classifier.classify(6.2, 5.7, 46.0, 3.0, ranges)).isEqualTo(MeatClass.PREMIUM);
    }

    @Test
    void ct08Pse() {
        assertThat(classifier.classify(5.6, 5.5, 52.0, 6.0, ranges)).isEqualTo(MeatClass.PSE);
    }

    @Test
    void ct09Dfd() {
        assertThat(classifier.classify(null, 6.3, 40.0, 2.0, ranges)).isEqualTo(MeatClass.DFD);
    }

    @Test
    void ct10UnclassifiedWhenNoRuleMatches() {
        assertThat(classifier.classify(6.2, 5.7, 49.5, 3.0, ranges)).isEqualTo(MeatClass.UNCLASSIFIED);
    }

    @Test
    void rnAcidMeat() {
        assertThat(classifier.classify(6.0, 5.3, 47.0, 7.0, ranges)).isEqualTo(MeatClass.RN);
    }

    @Test
    void ct11WaterLoss() {
        assertThat(classifier.waterLossPct(100.0, 95.0)).isEqualTo(5.0);
    }

    @Test
    void deltaPhIsAbsolute() {
        MeatQualityResult r = classifier.evaluate(6.2, 5.7, 46.0, 8.0, 6.0, 100.0, 97.0, ranges);
        assertThat(r.deltaPh()).isEqualTo(0.5);
        assertThat(r.meatClass()).isEqualTo(MeatClass.PREMIUM);
    }
}
