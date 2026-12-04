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

/** Lesion found on a carcass (RF27). */
@Entity
@Table(name = "lesions")
@Getter
@Setter
@NoArgsConstructor
public class Lesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carcass_id")
    private Carcass carcass;

    @Column(name = "type", nullable = false, length = 100)
    private String type;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "possible_cause", length = 255)
    private String possibleCause;
}
