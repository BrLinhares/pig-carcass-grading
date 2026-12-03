package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.ReceptionInspection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceptionInspectionRepository extends JpaRepository<ReceptionInspection, Long> {

    Optional<ReceptionInspection> findByBatchId(Long batchId);
}
