package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.Pathology;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PathologyRepository extends JpaRepository<Pathology, Long> {

    List<Pathology> findByActiveTrueOrderByCode();
}
