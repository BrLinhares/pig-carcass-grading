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

/** Meat quality measurements and class (RF13, RF15). */
@Entity
@Table(name = "meat_qualities")
@Getter
@Setter
@NoArgsConstructor
public class MeatQuality {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carcass_id", unique = true)
    private Carcass carcass;

    @Column(name = "ph_initial")
    private Double phInitial;

    @Column(name = "ph_final")
    private Double phFinal;

    @Column(name = "delta_ph")
    private Double deltaPh;

    @Column(name = "color_l")
    private Double colorL;

    @Column(name = "color_a")
    private Double colorA;

    @Column(name = "color_b")
    private Double colorB;

    @Column(name = "hue_degrees")
    private Double hueDegrees;

    @Column(name = "chroma")
    private Double chroma;

    @Column(name = "marbling")
    private Integer marbling;

    @Column(name = "sample_initial_weight_g")
    private Double sampleInitialWeightG;

    @Column(name = "sample_final_weight_g")
    private Double sampleFinalWeightG;

    @Column(name = "water_loss_pct")
    private Double waterLossPct;

    @Enumerated(EnumType.STRING)
    @Column(name = "meat_class", length = 30)
    private MeatClass meatClass;
}
