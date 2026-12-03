package com.brlinhares.carcassgrading.controller;

import com.brlinhares.carcassgrading.dto.SupplierDto;
import com.brlinhares.carcassgrading.service.SupplierService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * UC08: pig suppliers and farms (RF05). Administrators edit; the reception team, veterinarians and
 * managers can read, because they pick the supplier and farm when a batch arrives.
 */
@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private static final String READERS =
            "hasAnyRole('ADMIN', 'RECEPTION_OPERATOR', 'VETERINARIAN', 'MANAGER')";

    private final SupplierService supplierService;

    @GetMapping
    @PreAuthorize(READERS)
    public Page<SupplierDto.Response> list(Pageable pageable) {
        return supplierService.list(pageable);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierDto.Response create(@Valid @RequestBody SupplierDto.Request request) {
        return supplierService.create(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize(READERS)
    public SupplierDto.Response get(@PathVariable Long id) {
        return supplierService.get(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SupplierDto.Response update(@PathVariable Long id, @Valid @RequestBody SupplierDto.Request request) {
        return supplierService.update(id, request);
    }

    @GetMapping("/{id}/farms")
    @PreAuthorize(READERS)
    public List<SupplierDto.FarmResponse> farms(@PathVariable Long id) {
        return supplierService.farms(id);
    }

    @PostMapping("/{id}/farms")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierDto.FarmResponse addFarm(@PathVariable Long id, @Valid @RequestBody SupplierDto.FarmRequest request) {
        return supplierService.addFarm(id, request);
    }
}
