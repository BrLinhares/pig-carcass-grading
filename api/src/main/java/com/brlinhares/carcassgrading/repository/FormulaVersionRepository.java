package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.FormulaVersion;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormulaVersionRepository extends JpaRepository<FormulaVersion, Long> {

    /** Formula version in force at a given moment (RN04). */
    Optional<FormulaVersion> findFirstByValidFromLessThanEqualOrderByValidFromDesc(OffsetDateTime moment);
}
