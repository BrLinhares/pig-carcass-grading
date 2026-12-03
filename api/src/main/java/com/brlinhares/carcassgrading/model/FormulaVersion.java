package com.brlinhares.carcassgrading.model;

import com.brlinhares.carcassgrading.service.calculation.FormulaCoefficients;
import com.brlinhares.carcassgrading.service.calculation.QualityRanges;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Versioned formula coefficients and quality class ranges (RF21, RN11). */
@Entity
@Table(name = "formula_versions")
@Getter
@Setter
@NoArgsConstructor
public class FormulaVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "coefficients", nullable = false, columnDefinition = "jsonb")
    private FormulaCoefficients coefficients;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "quality_ranges", nullable = false, columnDefinition = "jsonb")
    private QualityRanges qualityRanges;

    @Column(name = "valid_from", nullable = false)
    private OffsetDateTime validFrom;

    @Column(name = "valid_to")
    private OffsetDateTime validTo;
}
