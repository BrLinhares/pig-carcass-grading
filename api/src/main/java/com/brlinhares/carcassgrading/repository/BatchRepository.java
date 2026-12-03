package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.Batch;
import com.brlinhares.carcassgrading.model.BatchStatus;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchRepository extends JpaRepository<Batch, Long> {

    boolean existsByNumber(String number);

    Page<Batch> findByStatus(BatchStatus status, Pageable pageable);

    List<Batch> findByFarmSupplierIdAndStatusOrderByDateDesc(Long supplierId, BatchStatus status);
}
