package com.brlinhares.carcassgrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Carcass measurements (RF11, RF27) and calculated indicators (RF12). Weights are of the left half carcass. */
@Entity
@Table(name = "carcasses")
@Getter
@Setter
@NoArgsConstructor
public class Carcass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pig_id", unique = true)
    private Pig pig;

    @Column(name = "hot_weight_kg")
    private Double hotWeightKg;

    @Column(name = "temperature_c")
    private Double temperatureC;

    @Column(name = "weighing_date")
    private LocalDate weighingDate;

    @Column(name = "chilled_weight_kg")
    private Double chilledWeightKg;

    @Column(name = "length_to_atlas_cm")
    private Double lengthToAtlasCm;

    @Column(name = "length_to_first_rib_cm")
    private Double lengthToFirstRibCm;

    @Column(name = "muscle_score")
    private Integer muscleScore;

    @Column(name = "backfat_first_rib_mm")
    private Double backfatFirstRibMm;

    @Column(name = "backfat_last_rib_mm")
    private Double backfatLastRibMm;

    @Column(name = "backfat_lumbar_mm")
    private Double backfatLumbarMm;

    @Column(name = "backfat_length_cm")
    private Double backfatLengthCm;

    @Column(name = "muscle_depth_mm")
    private Double muscleDepthMm;

    @Column(name = "fat_area_cm2")
    private Double fatAreaCm2;

    @Column(name = "loin_eye_area_cm2")
    private Double loinEyeAreaCm2;

    @Column(name = "medial_length_cm")
    private Double medialLengthCm;

    @Column(name = "lateral_length_cm")
    private Double lateralLengthCm;

    @Column(name = "section_diameter_cm")
    private Double sectionDiameterCm;

    @Column(name = "average_backfat_mm")
    private Double averageBackfatMm;

    @Column(name = "carcass_yield_pct")
    private Double carcassYieldPct;

    @Column(name = "total_carcass_kg")
    private Double totalCarcassKg;

    @Column(name = "chilling_loss_pct")
    private Double chillingLossPct;

    @Column(name = "lean_meat_yield_pct")
    private Double leanMeatYieldPct;

    @Column(name = "chilled_lean_meat_kg")
    private Double chilledLeanMeatKg;

    @Column(name = "lean_to_fat_ratio")
    private Double leanToFatRatio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formula_version_id")
    private FormulaVersion formulaVersion;
}
