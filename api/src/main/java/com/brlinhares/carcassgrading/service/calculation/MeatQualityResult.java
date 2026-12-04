package com.brlinhares.carcassgrading.service.calculation;

import com.brlinhares.carcassgrading.model.MeatClass;

public record MeatQualityResult(
        Double deltaPh,
        Double hueDegrees,
        Double chroma,
        Double waterLossPct,
        MeatClass meatClass) {
}
