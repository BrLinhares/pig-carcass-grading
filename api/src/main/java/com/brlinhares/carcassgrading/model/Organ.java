package com.brlinhares.carcassgrading.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Organ or lesion region code table, codes 40 to 48 (Annex A). */
@Entity
@Table(name = "organs")
@Getter
@Setter
@NoArgsConstructor
public class Organ {

    @Id
    @Column(name = "code")
    private Integer code;

    @Column(name = "description", nullable = false, length = 100)
    private String description;
}
