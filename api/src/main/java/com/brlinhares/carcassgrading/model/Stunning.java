package com.brlinhares.carcassgrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Stunning setup of the batch (RF24). Animal welfare only, never used in grading (RN12). */
@Entity
@Table(name = "stunnings")
@Getter
@Setter
@NoArgsConstructor
public class Stunning {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", unique = true)
    private Batch batch;

    @Column(name = "box_area")
    private Double boxArea;

    @Column(name = "structure_type", length = 100)
    private String structureType;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", length = 30)
    private StunningMethod method;

    @Column(name = "voltage")
    private Double voltage;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;
}
