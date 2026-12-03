package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    boolean existsByTaxId(String taxId);
}
