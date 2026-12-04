package com.brlinhares.carcassgrading.controller;

import com.brlinhares.carcassgrading.dto.BatchDto;
import com.brlinhares.carcassgrading.model.BatchStatus;
import com.brlinhares.carcassgrading.service.BatchService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** UC02 (pre-slaughter) and the start and end of slaughter (RF09). */
@RestController
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
public class BatchController {

    private static final String STAFF =
            "hasAnyRole('RECEPTION_OPERATOR', 'GRADING_OPERATOR', 'VETERINARIAN', 'MANAGER')";

    private final BatchService batchService;

    @GetMapping
    @PreAuthorize(STAFF)
    public Page<BatchDto.Response> list(@RequestParam(required = false) BatchStatus status, Pageable pageable) {
        return batchService.list(status, pageable);
    }

    @PostMapping
    @PreAuthorize("hasRole('RECEPTION_OPERATOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchDto.Response receive(@Valid @RequestBody BatchDto.Request request) {
        return batchService.receive(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize(STAFF)
    public BatchDto.Response get(@PathVariable Long id) {
        return batchService.get(id);
    }

    @GetMapping("/{id}/sample")
    @PreAuthorize(STAFF)
    public BatchDto.SampleResponse sample(@PathVariable Long id) {
        return batchService.sample(id);
    }

    @PutMapping("/{id}/reception-inspection")
    @PreAuthorize("hasRole('RECEPTION_OPERATOR')")
    public BatchDto.ReceptionInspectionResponse receptionInspection(
            @PathVariable Long id, @Valid @RequestBody BatchDto.ReceptionInspectionRequest request) {
        return batchService.saveReceptionInspection(id, request);
    }

    @PutMapping("/{id}/resting-pens")
    @PreAuthorize("hasRole('RECEPTION_OPERATOR')")
    public BatchDto.RestingPenResponse restingPens(@PathVariable Long id,
                                                   @Valid @RequestBody BatchDto.RestingPenRequest request) {
        return batchService.saveRestingPens(id, request);
    }

    @GetMapping("/{id}/pigs")
    @PreAuthorize(STAFF)
    public List<BatchDto.PigResponse> pigs(@PathVariable Long id) {
        return batchService.pigs(id);
    }

    @PostMapping("/{id}/pigs")
    @PreAuthorize("hasAnyRole('RECEPTION_OPERATOR', 'GRADING_OPERATOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchDto.PigResponse markPig(@PathVariable Long id, @Valid @RequestBody BatchDto.PigRequest request) {
        return batchService.markPig(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('GRADING_OPERATOR')")
    public BatchDto.Response changeStatus(@PathVariable Long id, @Valid @RequestBody BatchDto.StatusRequest request) {
        return batchService.changeStatus(id, request.action());
    }
}
