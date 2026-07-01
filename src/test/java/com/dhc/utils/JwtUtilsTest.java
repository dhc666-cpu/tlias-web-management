package com.dhc.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.SignatureException;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    @Test
    void generateToken_shouldReturnNonNullToken() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1);
        claims.put("username", "testUser");

        String token = JwtUtils.generateToken(claims);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void generateToken_shouldCreateParsableToken() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 42);
        claims.put("username", "admin");

        String token = JwtUtils.generateToken(claims);
        Claims parsed = JwtUtils.parseToken(token);

        assertEquals(42, parsed.get("id", Integer.class));
        assertEquals("admin", parsed.get("username", String.class));
    }

    @Test
    void generateToken_withMultipleClaims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 10);
        claims.put("username", "empUser");
        claims.put("job", 2);

        String token = JwtUtils.generateToken(claims);
        Claims parsed = JwtUtils.parseToken(token);

        assertEquals(10, parsed.get("id", Integer.class));
        assertEquals("empUser", parsed.get("username", String.class));
        assertEquals(2, parsed.get("job", Integer.class));
    }

    @Test
    void parseToken_shouldHaveExpiration() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1);

        String token = JwtUtils.generateToken(claims);
        Claims parsed = JwtUtils.parseToken(token);

        assertNotNull(parsed.getExpiration());
    }

    @Test
    void parseToken_withInvalidSignature_shouldThrow() {
        assertThrows(SignatureException.class, () ->
                JwtUtils.parseToken("eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MX0.INVALID_SIGNATURE"));
    }

    @Test
    void parseToken_withMalformedToken_shouldThrow() {
        assertThrows(Exception.class, () -> JwtUtils.parseToken("not.a.valid.token"));
    }

    @Test
    void generateToken_differentClaimsProduceDifferentTokens() {
        Map<String, Object> claims1 = new HashMap<>();
        claims1.put("id", 1);
        Map<String, Object> claims2 = new HashMap<>();
        claims2.put("id", 2);

        String token1 = JwtUtils.generateToken(claims1);
        String token2 = JwtUtils.generateToken(claims2);

        assertNotEquals(token1, token2);
    }
}
