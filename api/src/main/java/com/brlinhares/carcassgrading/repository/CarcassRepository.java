package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.Carcass;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarcassRepository extends JpaRepository<Carcass, Long> {

    Optional<Carcass> findByPigId(Long pigId);
}
