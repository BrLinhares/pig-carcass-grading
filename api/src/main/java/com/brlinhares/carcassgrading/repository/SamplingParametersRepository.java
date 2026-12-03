package com.brlinhares.carcassgrading.repository;

import com.brlinhares.carcassgrading.model.SamplingParameters;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SamplingParametersRepository extends JpaRepository<SamplingParameters, Long> {

    Optional<SamplingParameters> findFirstByOrderByValidFromDesc();
}
