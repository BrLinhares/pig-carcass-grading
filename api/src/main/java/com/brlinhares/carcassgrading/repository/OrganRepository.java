package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.Organ;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganRepository extends JpaRepository<Organ, Integer> {
}
