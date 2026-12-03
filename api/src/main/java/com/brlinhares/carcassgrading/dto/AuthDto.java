package com.brlinhares.carcassgrading.dto;

import com.brlinhares.carcassgrading.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class AuthDto {

    private AuthDto() {
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
    }

    public record LoginResponse(String token, Instant expiresAt, Long userId, String name, Role role) {
    }
}
