package com.brlinhares.carcassgrading.service.calculation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

/** Test cases CT01 to CT05 of the SRS (section 12.2). */
class CarcassCalculatorTest {

    private final CarcassCalculator calculator = new CarcassCalculator();
    private final FormulaCoefficients coefficients = FormulaCoefficients.defaults();

    private CarcassIndicators calculate(Double live, Double hot, Double chilled, Double et1, Double et2, Double et3,
                                        Double pm, Double loin, Double fat) {
        return calculator.calculate(new CarcassMeasurements(live, hot, chilled, et1, et2, et3, pm, loin, fat),
                coefficients);
    }

    @Test
    void ct01AverageBackfatIsTheMeanOfTheThreeMeasurements() {
        assertThat(calculator.averageBackfat(18.0, 15.0, 12.0)).isEqualTo(15.0);
    }

    @Test
    void ct02LeanMeatYieldOfTheChilledCarcass() {
        CarcassIndicators i = calculate(null, null, 42.0, 18.0, 15.0, 12.0, 60.0, null, null);
        assertThat(i.leanMeatYieldPct()).isCloseTo(60.2, within(0.01));
    }

    @Test
    void ct03ChilledLeanMeatQuantity() {
        CarcassIndicators i = calculate(null, 44.0, null, 18.0, 15.0, 12.0, 60.0, null, null);
        assertThat(i.chilledLeanMeatKg()).isCloseTo(26.8, within(0.03));
    }

    @Test
    void ct04ChillingLoss() {
        CarcassIndicators i = calculate(null, 44.0, 42.0, null, null, null, null, null, null);
        assertThat(i.chillingLossPct()).isCloseTo(4.5, within(0.05));
    }

    @Test
    void ct05LeanToFatRatio() {
        CarcassIndicators i = calculate(null, null, null, null, null, null, null, 45.2, 12.1);
        assertThat(i.leanToFatRatio()).isEqualTo(3.74);
    }

    @Test
    void totalCarcassAndYieldUseTheHalfCarcass() {
        CarcassIndicators i = calculate(110.0, 44.0, null, null, null, null, null, null, null);
        assertThat(i.totalCarcassKg()).isEqualTo(90.2);
        assertThat(i.carcassYieldPct()).isEqualTo(40.0);
    }

    @Test
    void missingInputsGiveNullIndicators() {
        CarcassIndicators i = calculate(null, null, null, null, null, null, null, null, null);
        assertThat(i).isEqualTo(new CarcassIndicators(null, null, null, null, null, null, null));
    }
}
