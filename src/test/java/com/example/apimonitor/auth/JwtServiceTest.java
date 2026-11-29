package com.example.apimonitor.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void acceptsItsOwnTokenAndRejectsATokenSignedWithAnotherKey() {
        JwtService issuer = new JwtService(secret((byte) 1));
        JwtService otherIssuer = new JwtService(secret((byte) 2));
        String token = issuer.issue("owner@example.com");

        assertEquals("owner@example.com", issuer.verifiedSubject(token).orElseThrow());
        assertTrue(otherIssuer.verifiedSubject(token).isEmpty());
        assertTrue(issuer.verifiedSubject("invalid-token").isEmpty());
    }

    private String secret(byte value) {
        byte[] key = new byte[32];
        Arrays.fill(key, value);
        return Base64.getEncoder().encodeToString(key);
    }
}
