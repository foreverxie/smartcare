package com.smartcare.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    private final SecretKey key;

    public JwtService(@Value("${app.jwt.secret:smartcare-secret-key-smartcare-secret-key}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long uid, String role, String username) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(uid))
                .claims(Map.of("role", role, "username", username))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(3600 * 12)))
                .signWith(key)
                .compact();
    }
}
