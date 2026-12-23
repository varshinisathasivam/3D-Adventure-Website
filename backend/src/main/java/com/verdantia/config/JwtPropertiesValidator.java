package com.verdantia.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Validates that a non-blank JWT signing secret of at least 32 characters
 * is configured on startup.
 */
@Component
public class JwtPropertiesValidator {

    private final String jwtSecret;

    public JwtPropertiesValidator(@Value("${app.jwt.secret:}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    @PostConstruct
    public void validate() {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException(
                    "Missing required JWT_SECRET configuration: set the JWT_SECRET environment variable (minimum 32 characters)."
            );
        }
        if (jwtSecret.trim().length() < 32) {
            throw new IllegalStateException(
                    "Invalid JWT_SECRET configuration: JWT_SECRET must be at least 32 characters long."
            );
        }
    }
}
