package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.Pig;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PigRepository extends JpaRepository<Pig, Long> {

    List<Pig> findByBatchIdOrderByNumber(Long batchId);

    long countByBatchId(Long batchId);

    boolean existsByBatchIdAndNumber(Long batchId, Integer number);
}
