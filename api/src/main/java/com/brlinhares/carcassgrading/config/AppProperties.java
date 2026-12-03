package com.brlinhares.carcassgrading.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Application settings. Every secret comes from environment variables (see .env.example);
 * nothing sensitive has a default value in the code.
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Bootstrap bootstrap, Cors cors) {

    /** JWT signing secret (at least 32 bytes) and session length (RNF04: 30 minutes). */
    public record Jwt(String secret, long expirationMinutes) {
    }

    /** First administrator, created only when the users table is empty and both values are set. */
    public record Bootstrap(String adminName, String adminEmail, String adminPassword) {
    }

    public record Cors(List<String> allowedOrigins) {
    }
}
