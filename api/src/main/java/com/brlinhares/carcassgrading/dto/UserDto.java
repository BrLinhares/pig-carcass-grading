package com.brlinhares.carcassgrading.dto;

import com.brlinhares.carcassgrading.model.Role;
import com.brlinhares.carcassgrading.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class UserDto {

    private UserDto() {
    }

    /** Password is required on create and optional on update (blank keeps the current one). */
    public record Request(
            @NotBlank @Size(max = 150) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @Size(min = 8, max = 72) String password,
            @NotNull Role role,
            @Size(max = 30) String crmv,
            Long supplierId) {
    }

    public record ActiveRequest(@NotNull Boolean active) {
    }

    public record Response(Long id, String name, String email, Role role, String crmv, Long supplierId,
                           Boolean active) {

        public static Response of(User u) {
            return new Response(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getCrmv(),
                    u.getSupplier() == null ? null : u.getSupplier().getId(), u.getActive());
        }
    }
}
