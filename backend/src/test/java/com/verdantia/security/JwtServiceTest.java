package com.verdantia.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String VALID_SECRET = "verdantia-unit-test-jwt-secret-key-32-chars!";

    @Test
    void generatesAndValidatesTokenForMatchingEmail() {
        JwtService jwtService = new JwtService(VALID_SECRET, 60_000L);
        String token = jwtService.generateToken(7L, "kiru@verdantia.test", "USER");

        assertNotNull(token);
        assertEquals("kiru@verdantia.test", jwtService.extractEmail(token));
        assertTrue(jwtService.isTokenValid(token, "KIRU@verdantia.test"));
        assertFalse(jwtService.isTokenValid(token, "other@verdantia.test"));
    }

    @Test
    void rejectsExpiredAndTamperedTokens() {
        JwtService expiredService = new JwtService(VALID_SECRET, -1_000L);
        String expiredToken = expiredService.generateToken(7L, "kiru@verdantia.test", "USER");
        assertFalse(expiredService.isTokenValid(expiredToken, "kiru@verdantia.test"));

        JwtService validService = new JwtService(VALID_SECRET, 60_000L);
        String validToken = validService.generateToken(7L, "kiru@verdantia.test", "USER");
        String tampered = validToken.substring(0, validToken.length() - 4) + "xxxx";
        assertFalse(validService.isTokenValid(tampered, "kiru@verdantia.test"));
        assertFalse(validService.isTokenValid("not.a.jwt", "kiru@verdantia.test"));
    }

    @Test
    void rejectsShortOrBlankSigningSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 60_000L));
        assertThrows(IllegalArgumentException.class, () -> new JwtService("   ", 60_000L));
    }
}
