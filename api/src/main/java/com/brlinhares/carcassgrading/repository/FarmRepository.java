package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.Farm;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FarmRepository extends JpaRepository<Farm, Long> {

    List<Farm> findBySupplierIdOrderByName(Long supplierId);
}
