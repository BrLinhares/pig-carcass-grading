package com.brlinhares.carcassgrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Parameters of the sample size calculation (RF38). The latest row is in force. */
@Entity
@Table(name = "sampling_parameters")
@Getter
@Setter
@NoArgsConstructor
public class SamplingParameters {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "confidence", nullable = false)
    private Double confidence;

    @Column(name = "margin_of_error", nullable = false)
    private Double marginOfError;

    @Column(name = "proportion", nullable = false)
    private Double proportion;

    @Column(name = "valid_from", nullable = false)
    private OffsetDateTime validFrom;
}
