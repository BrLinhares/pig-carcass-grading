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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Veterinary inspection of the hot carcass (RF14). Condemned carcasses require a reason (RN19). */
@Entity
@Table(name = "carcass_inspections")
@Getter
@Setter
@NoArgsConstructor
public class CarcassInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carcass_id", unique = true)
    private Carcass carcass;

    @Column(name = "viscera_condemned", nullable = false)
    private Boolean visceraCondemned = Boolean.FALSE;

    @Column(name = "carcass_condemned", nullable = false)
    private Boolean carcassCondemned = Boolean.FALSE;

    @Column(name = "reason", length = 255)
    private String reason;

    @Column(name = "left_side", length = 255)
    private String leftSide;

    @Column(name = "right_side", length = 255)
    private String rightSide;

    @Enumerated(EnumType.STRING)
    @Column(name = "destination", length = 30)
    private CarcassDestination destination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veterinarian_id")
    private User veterinarian;

    @Column(name = "final_notes", columnDefinition = "text")
    private String finalNotes;
}
