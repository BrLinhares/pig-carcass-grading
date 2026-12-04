package com.brlinhares.carcassgrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

/** Counts from the inspection at reception (RF07). */
@Entity
@Table(name = "reception_inspections")
@Getter
@Setter
@NoArgsConstructor
public class ReceptionInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", unique = true)
    private Batch batch;

    @Column(name = "fractures", nullable = false)
    private Integer fractures = 0;

    @Column(name = "bruises", nullable = false)
    private Integer bruises = 0;

    @Column(name = "recumbent", nullable = false)
    private Integer recumbent = 0;

    @Column(name = "prolapse", nullable = false)
    private Integer prolapse = 0;

    @Column(name = "dead", nullable = false)
    private Integer dead = 0;

    @Column(name = "wounds", nullable = false)
    private Integer wounds = 0;

    @Column(name = "vesicles", nullable = false)
    private Integer vesicles = 0;

    @Column(name = "other", nullable = false)
    private Integer other = 0;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;
}
