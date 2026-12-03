package com.brlinhares.carcassgrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Marked animal of the batch sample (RF10). Its number follows it to the carcass. */
@Entity
@Table(name = "pigs")
@Getter
@Setter
@NoArgsConstructor
public class Pig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id")
    private Batch batch;

    @Column(name = "number", nullable = false)
    private Integer number;

    @Column(name = "live_weight_kg")
    private Double liveWeightKg;

    @Column(name = "body_score")
    private Integer bodyScore;

    @Column(name = "sow", nullable = false)
    private Boolean sow = Boolean.FALSE;
}
