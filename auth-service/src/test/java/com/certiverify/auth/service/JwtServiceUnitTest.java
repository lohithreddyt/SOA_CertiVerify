package com.certiverify.auth.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceUnitTest {

    private static final String SECRET =
            "CertiVerifySecretKey2026SecureJwtKeyForProject";

    @Test
    void generatedTokenContainsEmailAndRoleClaims() {
        JwtService service = new JwtService(SECRET, 60_000);
        String token = service.generateToken("college@example.com", "INSTITUTION");

        var claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("college@example.com", claims.getSubject());
        assertEquals("INSTITUTION", claims.get("role"));
        assertNotNull(claims.getExpiration());
    }
}
