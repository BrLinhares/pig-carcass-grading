package com.brlinhares.carcassgrading.service;

import com.brlinhares.carcassgrading.dto.SupplierDto;
import com.brlinhares.carcassgrading.exception.BusinessRuleException;
import com.brlinhares.carcassgrading.exception.NotFoundException;
import com.brlinhares.carcassgrading.model.AuditAction;
import com.brlinhares.carcassgrading.model.Farm;
import com.brlinhares.carcassgrading.model.Supplier;
import com.brlinhares.carcassgrading.repository.FarmRepository;
import com.brlinhares.carcassgrading.repository.SupplierRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Pig suppliers and their farms (RF05). */
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository suppliers;
    private final FarmRepository farms;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public Page<SupplierDto.Response> list(Pageable pageable) {
        return suppliers.findAll(pageable).map(SupplierDto.Response::of);
    }

    @Transactional(readOnly = true)
    public SupplierDto.Response get(Long id) {
        return SupplierDto.Response.of(find(id));
    }

    @Transactional
    public SupplierDto.Response create(SupplierDto.Request request) {
        if (suppliers.existsByTaxId(request.taxId())) {
            throw new BusinessRuleException("RF05", "Já existe um fornecedor com este CPF/CNPJ.");
        }
        Supplier supplier = new Supplier();
        apply(supplier, request);
        SupplierDto.Response response = SupplierDto.Response.of(suppliers.save(supplier));
        audit.record("Supplier", supplier.getId(), AuditAction.CREATE, null, response);
        return response;
    }

    @Transactional
    public SupplierDto.Response update(Long id, SupplierDto.Request request) {
        Supplier supplier = find(id);
        SupplierDto.Response before = SupplierDto.Response.of(supplier);
        if (!supplier.getTaxId().equals(request.taxId()) && suppliers.existsByTaxId(request.taxId())) {
            throw new BusinessRuleException("RF05", "Já existe um fornecedor com este CPF/CNPJ.");
        }
        apply(supplier, request);
        SupplierDto.Response after = SupplierDto.Response.of(supplier);
        audit.record("Supplier", id, AuditAction.UPDATE, before, after);
        return after;
    }

    @Transactional(readOnly = true)
    public List<SupplierDto.FarmResponse> farms(Long supplierId) {
        find(supplierId);
        return farms.findBySupplierIdOrderByName(supplierId).stream().map(SupplierDto.FarmResponse::of).toList();
    }

    @Transactional
    public SupplierDto.FarmResponse addFarm(Long supplierId, SupplierDto.FarmRequest request) {
        Farm farm = new Farm();
        farm.setSupplier(find(supplierId));
        farm.setName(request.name());
        farm.setCode(request.code());
        farm.setCity(request.city());
        farm.setState(request.state() == null ? null : request.state().toUpperCase());
        SupplierDto.FarmResponse response = SupplierDto.FarmResponse.of(farms.save(farm));
        audit.record("Farm", farm.getId(), AuditAction.CREATE, null, response);
        return response;
    }

    private Supplier find(Long id) {
        return suppliers.findById(id).orElseThrow(() -> new NotFoundException("Supplier", id));
    }

    private void apply(Supplier supplier, SupplierDto.Request request) {
        supplier.setLegalName(request.legalName());
        supplier.setTaxId(request.taxId());
        supplier.setAddress(request.address());
        supplier.setPhone(request.phone());
        supplier.setEmail(request.email());
        supplier.setActive(request.active() == null || request.active());
    }
}
