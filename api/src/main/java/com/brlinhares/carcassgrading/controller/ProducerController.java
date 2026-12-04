package com.brlinhares.carcassgrading.controller;

import com.brlinhares.carcassgrading.dto.ProducerDto;
import com.brlinhares.carcassgrading.service.ProducerService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Producer area (RF36, RF37): read only, own batches only. */
@RestController
@RequestMapping("/api/v1/producer")
@PreAuthorize("hasRole('PRODUCER')")
@RequiredArgsConstructor
public class ProducerController {

    private final ProducerService producerService;

    @GetMapping("/batches")
    public List<ProducerDto.BatchSummary> batches() {
        return producerService.myBatches();
    }
}
