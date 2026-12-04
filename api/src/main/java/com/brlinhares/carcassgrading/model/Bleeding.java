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

/** Stunning and bleeding of one marked animal (RF25). Occurrence codes 1 to 4. */
@Entity
@Table(name = "bleedings")
@Getter
@Setter
@NoArgsConstructor
public class Bleeding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pig_id", unique = true)
    private Pig pig;

    @Column(name = "attempts")
    private Integer attempts;

    @Column(name = "time_to_bleeding_sec")
    private Integer timeToBleedingSec;

    @Column(name = "bleeding_time_sec")
    private Integer bleedingTimeSec;

    @Column(name = "occurrence")
    private Integer occurrence;
}
