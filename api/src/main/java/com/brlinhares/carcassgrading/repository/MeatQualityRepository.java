package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.MeatQuality;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeatQualityRepository extends JpaRepository<MeatQuality, Long> {

    Optional<MeatQuality> findByCarcassId(Long carcassId);
}
