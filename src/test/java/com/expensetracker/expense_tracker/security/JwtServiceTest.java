package com.expensetracker.expense_tracker.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder().encodeToString(
            "test-secret-key-that-is-at-least-32-bytes-long!".getBytes(StandardCharsets.UTF_8));

    private static final String OTHER_SECRET = Base64.getEncoder().encodeToString(
            "another-different-secret-key-with-32-plus-bytes".getBytes(StandardCharsets.UTF_8));

    private final JwtService jwtService = new JwtService(SECRET, 60_000);

    @Test
    void generatedToken_isValid_andContainsEmail() {
        String token = jwtService.generateToken("asha@gmail.com");

        assertTrue(jwtService.isTokenValid(token));
        assertEquals("asha@gmail.com", jwtService.extractEmail(token));
    }

    @Test
    void tamperedToken_isInvalid() {
        String token = jwtService.generateToken("asha@gmail.com");
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertFalse(jwtService.isTokenValid(tampered));
    }

    @Test
    void expiredToken_isInvalid() {
        JwtService shortLived = new JwtService(SECRET, -1000);
        String token = shortLived.generateToken("asha@gmail.com");

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void tokenSignedWithOtherSecret_isInvalid() {
        JwtService other = new JwtService(OTHER_SECRET, 60_000);
        String token = other.generateToken("asha@gmail.com");

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void garbageText_isInvalid() {
        assertFalse(jwtService.isTokenValid("this-is-not-a-jwt"));
    }
}