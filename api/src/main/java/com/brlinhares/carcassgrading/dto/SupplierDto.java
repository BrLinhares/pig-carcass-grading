package com.brlinhares.carcassgrading.dto;

import com.brlinhares.carcassgrading.model.Farm;
import com.brlinhares.carcassgrading.model.Supplier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class SupplierDto {

    private SupplierDto() {
    }

    public record Request(
            @NotBlank @Size(max = 200) String legalName,
            @NotBlank @Pattern(regexp = "[0-9./-]{11,18}", message = "CPF ou CNPJ inválido") String taxId,
            @Size(max = 255) String address,
            @Size(max = 30) String phone,
            @Email @Size(max = 150) String email,
            Boolean active) {
    }

    public record Response(Long id, String legalName, String taxId, String address, String phone, String email,
                           Boolean active) {

        public static Response of(Supplier s) {
            return new Response(s.getId(), s.getLegalName(), s.getTaxId(), s.getAddress(), s.getPhone(),
                    s.getEmail(), s.getActive());
        }
    }

    public record FarmRequest(
            @NotBlank @Size(max = 150) String name,
            @Size(max = 50) String code,
            @Size(max = 100) String city,
            @Size(min = 2, max = 2) String state) {
    }

    public record FarmResponse(Long id, Long supplierId, String name, String code, String city, String state) {

        public static FarmResponse of(Farm f) {
            return new FarmResponse(f.getId(), f.getSupplier().getId(), f.getName(), f.getCode(), f.getCity(),
                    f.getState());
        }
    }
}
