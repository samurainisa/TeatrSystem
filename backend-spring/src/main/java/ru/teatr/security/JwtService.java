package ru.teatr.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import ru.teatr.accounts.UserEntity;
import ru.teatr.config.AppProperties;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final Duration accessLifetime;
    private final Duration refreshLifetime;

    public JwtService(AppProperties props) {
        byte[] secret = props.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        this.secretKey = Keys.hmacShaKeyFor(secret);
        this.accessLifetime = Duration.ofMinutes(props.getJwt().getAccessMinutes());
        this.refreshLifetime = Duration.ofDays(props.getJwt().getRefreshDays());
    }

    public String generateAccessToken(UserEntity user) {
        return generateToken(user, "access", accessLifetime);
    }

    public String generateRefreshToken(UserEntity user) {
        return generateToken(user, "refresh", refreshLifetime);
    }

    public String extractUsername(String token) {
        return parse(token).getPayload().getSubject();
    }

    public boolean isRefreshToken(String token) {
        Claims claims = parse(token).getPayload();
        return "refresh".equals(claims.get("type", String.class));
    }

    public boolean isAccessToken(String token) {
        Claims claims = parse(token).getPayload();
        return "access".equals(claims.get("type", String.class));
    }

    public Jws<Claims> parse(String token) throws JwtException {
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token);
    }

    private String generateToken(UserEntity user, String type, Duration lifetime) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(lifetime);
        Map<String, Object> claims = Map.of(
            "type", type,
            "role", user.getRole().getCode(),
            "username", user.getUsername()
        );
        return Jwts.builder()
            .claims(claims)
            .subject(user.getUsername())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiresAt))
            .signWith(secretKey)
            .compact();
    }
}
