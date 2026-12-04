package com.brlinhares.carcassgrading.controller;

import com.brlinhares.carcassgrading.dto.ReferenceDto;
import com.brlinhares.carcassgrading.repository.OrganRepository;
import com.brlinhares.carcassgrading.repository.PathologyRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Pathology and organ codes (Annex A), for the lookup fields (RF32). */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ReferenceDataController {

    private final PathologyRepository pathologies;
    private final OrganRepository organs;

    @GetMapping("/pathologies")
    public List<ReferenceDto> pathologies() {
        return pathologies.findByActiveTrueOrderByCode().stream()
                .map(p -> new ReferenceDto(p.getCode(), p.getDescription()))
                .toList();
    }

    @GetMapping("/organs")
    public List<ReferenceDto> organs() {
        return organs.findAll(Sort.by("code")).stream()
                .map(o -> new ReferenceDto(o.getCode(), o.getDescription()))
                .toList();
    }
}
