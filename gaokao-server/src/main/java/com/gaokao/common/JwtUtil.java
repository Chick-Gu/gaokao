package com.gaokao.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtil {
    private static final String SECRET = "gaokao-volunteer-system-jwt-secret-key-2026";
    private static final long EXPIRE = 7 * 24 * 60 * 60 * 1000L; // 7天

    private static SecretKey key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    public static String generate(Long userId, String role) {
        return Jwts.builder()
            .subject(String.valueOf(userId))
            .claim("role", role)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + EXPIRE))
            .signWith(key())
            .compact();
    }

    public static Claims parse(String token) {
        try {
            return Jwts.parser().verifyWith(key()).build()
                .parseSignedClaims(token).getPayload();
        } catch (Exception e) { return null; }
    }

    public static Long getUserId(String token) {
        Claims c = parse(token);
        return c != null ? Long.valueOf(c.getSubject()) : null;
    }

    public static String getRole(String token) {
        Claims c = parse(token);
        return c != null ? c.get("role", String.class) : null;
    }
}
