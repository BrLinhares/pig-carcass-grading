package com.brlinhares.carcassgrading.service.calculation;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import org.springframework.stereotype.Component;

/**
 * Cochran's sample size with finite population correction (SRS 5.3, RN23).
 *
 * <pre>
 * n0 = Z^2 * p * (1 - p) / e^2
 * n  = ceil( n0 / (1 + (n0 - 1) / N) ), never more than N
 * </pre>
 */
@Component
public class SampleSizeCalculator {

    public int sampleSize(int loadSize, double confidence, double marginOfError, double proportion) {
        if (loadSize <= 0) {
            throw new IllegalArgumentException("Load size must be positive");
        }
        double z = zScore(confidence);
        double n0 = z * z * proportion * (1 - proportion) / (marginOfError * marginOfError);
        double n = n0 / (1 + (n0 - 1) / loadSize);
        // Small tolerance so floating point noise (e.g. 50.0000001) does not add an animal.
        int rounded = (int) Math.ceil(n - 1e-9);
        return Math.min(Math.max(rounded, 1), loadSize);
    }

    /**
     * Sample size plus a systematic selection: one animal every k = N / n, starting at a number drawn
     * between 1 and k, so the sample is not biased. Pass a seeded generator to get a repeatable plan.
     */
    public SampleSize plan(int loadSize, double confidence, double marginOfError, double proportion,
                           RandomGenerator random) {
        int n = sampleSize(loadSize, confidence, marginOfError, proportion);
        int interval = Math.max(loadSize / n, 1);
        int start = interval == 1 ? 1 : random.nextInt(1, interval + 1);
        List<Integer> animals = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            animals.add(start + i * interval);
        }
        return new SampleSize(loadSize, n, interval, start, List.copyOf(animals));
    }

    /** Two-sided z value for a confidence level, e.g. 0.95 gives 1.96. */
    static double zScore(double confidence) {
        if (confidence <= 0 || confidence >= 1) {
            throw new IllegalArgumentException("Confidence must be between 0 and 1");
        }
        double z = inverseNormal(1 - (1 - confidence) / 2);
        return Math.round(z * 100) / 100.0;
    }

    /** Acklam's rational approximation of the standard normal quantile (relative error < 1.15e-9). */
    static double inverseNormal(double p) {
        double[] a = {-3.969683028665376e+01, 2.209460984245205e+02, -2.759285104469687e+02,
                1.383577518672690e+02, -3.066479806614716e+01, 2.506628277459239e+00};
        double[] b = {-5.447609879822406e+01, 1.615858368580409e+02, -1.556989798598866e+02,
                6.680131188771972e+01, -1.328068155288572e+01};
        double[] c = {-7.784894002430293e-03, -3.223964580411365e-01, -2.400758277161838e+00,
                -2.549732539343734e+00, 4.374664141464968e+00, 2.938163982698783e+00};
        double[] d = {7.784695709041462e-03, 3.224671290700398e-01, 2.445134137142996e+00,
                3.754408661907416e+00};
        double low = 0.02425;
        double high = 1 - low;
        if (p < low) {
            double q = Math.sqrt(-2 * Math.log(p));
            return (((((c[0] * q + c[1]) * q + c[2]) * q + c[3]) * q + c[4]) * q + c[5])
                    / ((((d[0] * q + d[1]) * q + d[2]) * q + d[3]) * q + 1);
        }
        if (p <= high) {
            double q = p - 0.5;
            double r = q * q;
            return (((((a[0] * r + a[1]) * r + a[2]) * r + a[3]) * r + a[4]) * r + a[5]) * q
                    / (((((b[0] * r + b[1]) * r + b[2]) * r + b[3]) * r + b[4]) * r + 1);
        }
        double q = Math.sqrt(-2 * Math.log(1 - p));
        return -(((((c[0] * q + c[1]) * q + c[2]) * q + c[3]) * q + c[4]) * q + c[5])
                / ((((d[0] * q + d[1]) * q + d[2]) * q + d[3]) * q + 1);
    }
}
