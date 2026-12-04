package com.brlinhares.carcassgrading.service.calculation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.SplittableRandom;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

/** Sample size table of SRS section 5.3 (95% confidence, 10% margin, p = 0.5). */
class SampleSizeCalculatorTest {

    private final SampleSizeCalculator calculator = new SampleSizeCalculator();

    @ParameterizedTest
    @CsvSource({"30,24,1", "50,34,1", "100,50,2", "150,59,2", "200,66,3", "300,73,4", "500,81,6"})
    void matchesTheSrsTable(int load, int expectedSample, int expectedInterval) {
        SampleSize plan = calculator.plan(load, 0.95, 0.10, 0.5, new SplittableRandom(7));
        assertThat(plan.sampleSize()).isEqualTo(expectedSample);
        assertThat(plan.interval()).isEqualTo(expectedInterval);
        assertThat(plan.suggestedAnimals()).hasSize(expectedSample);
        assertThat(plan.suggestedAnimals()).allMatch(n -> n >= 1 && n <= load);
        assertThat(plan.suggestedAnimals()).doesNotHaveDuplicates();
    }

    @Test
    void neverMoreThanTheLoad() {
        assertThat(calculator.sampleSize(5, 0.95, 0.10, 0.5)).isEqualTo(5);
    }

    @Test
    void zScoreFor95PercentIs196() {
        assertThat(SampleSizeCalculator.zScore(0.95)).isCloseTo(1.96, within(1e-9));
    }
}
