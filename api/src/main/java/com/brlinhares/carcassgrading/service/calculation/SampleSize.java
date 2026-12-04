package com.brlinhares.carcassgrading.service.calculation;

import java.util.List;

/**
 * Sample size for one truckload and the suggested systematic selection: one animal every
 * {@code interval}, starting at {@code start} (SRS 5.3).
 */
public record SampleSize(int loadSize, int sampleSize, int interval, int start, List<Integer> suggestedAnimals) {
}
