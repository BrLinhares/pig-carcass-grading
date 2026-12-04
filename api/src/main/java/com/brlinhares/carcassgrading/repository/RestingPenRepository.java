package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.RestingPen;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestingPenRepository extends JpaRepository<RestingPen, Long> {

    Optional<RestingPen> findByBatchId(Long batchId);
}
