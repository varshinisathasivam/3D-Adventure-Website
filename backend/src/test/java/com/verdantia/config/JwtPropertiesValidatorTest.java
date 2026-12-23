package com.verdantia.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtPropertiesValidatorTest {

    @Test
    void failsWhenJwtSecretIsMissingOrBlank() {
        IllegalStateException nullEx = assertThrows(
                IllegalStateException.class,
                () -> new JwtPropertiesValidator(null).validate()
        );
        assertTrue(nullEx.getMessage().contains("JWT_SECRET"));

        IllegalStateException blankEx = assertThrows(
                IllegalStateException.class,
                () -> new JwtPropertiesValidator("   ").validate()
        );
        assertTrue(blankEx.getMessage().contains("JWT_SECRET"));
    }

    @Test
    void failsWhenJwtSecretIsTooShort() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> new JwtPropertiesValidator("short-secret").validate()
        );
        assertTrue(ex.getMessage().contains("32"));
    }

    @Test
    void passesWhenJwtSecretMeetsMinimumLength() {
        assertDoesNotThrow(() ->
                new JwtPropertiesValidator("test-jwt-secret-key-at-least-32-characters-long!").validate()
        );
    }
}
