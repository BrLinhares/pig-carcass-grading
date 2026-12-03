package com.brlinhares.carcassgrading.dto;

import com.brlinhares.carcassgrading.model.PerformanceRating;
import java.time.LocalDate;

public final class ProducerDto {

    private ProducerDto() {
    }

    /**
     * Performance feedback of a batch (RF37). While the criteria are not defined, {@code rating}
     * is null and {@code status} is PENDING_CRITERIA.
     */
    public record Feedback(PerformanceRating rating, String status) {
    }

    public record BatchSummary(Long id, String number, LocalDate date, String farmName, Feedback feedback) {
    }
}
