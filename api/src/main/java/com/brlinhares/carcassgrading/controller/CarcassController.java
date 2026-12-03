package com.brlinhares.carcassgrading.controller;

import com.brlinhares.carcassgrading.dto.CarcassDto;
import com.brlinhares.carcassgrading.service.CarcassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** UC03 (grading) and UC11 (meat quality). Responses carry the calculated indicators. */
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasRole('GRADING_OPERATOR')")
@RequiredArgsConstructor
public class CarcassController {

    private final CarcassService carcassService;

    @PutMapping("/pigs/{pigId}/carcass")
    public CarcassDto.Response saveMeasurements(@PathVariable Long pigId, @Valid @RequestBody CarcassDto.Request request) {
        return carcassService.saveMeasurements(pigId, request);
    }

    @PutMapping("/carcasses/{carcassId}/quality")
    public CarcassDto.QualityResponse saveQuality(@PathVariable Long carcassId,
                                                  @Valid @RequestBody CarcassDto.QualityRequest request) {
        return carcassService.saveQuality(carcassId, request);
    }
}
