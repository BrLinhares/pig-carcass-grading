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

/** Resting pens data (RF08). Density = pigs / pens, calculated (RN15). */
@Entity
@Table(name = "resting_pens")
@Getter
@Setter
@NoArgsConstructor
public class RestingPen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", unique = true)
    private Batch batch;

    @Enumerated(EnumType.STRING)
    @Column(name = "handling_method", length = 30)
    private HandlingMethod handlingMethod;

    @Column(name = "pen_count")
    private Integer penCount;

    @Column(name = "density")
    private Double density;

    @Column(name = "sprinkling")
    private Boolean sprinkling;

    @Column(name = "water_diet_hours")
    private Double waterDietHours;

    @Column(name = "pre_slaughter_handling", length = 255)
    private String preSlaughterHandling;
}
