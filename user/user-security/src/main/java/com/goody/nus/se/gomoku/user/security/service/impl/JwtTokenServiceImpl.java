package com.goody.nus.se.gomoku.user.security.service.impl;

import com.goody.nus.se.gomoku.user.security.service.IJwtTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token Service Implementation
 *
 * @author Goody
 * @version 1.0, 2025/10/8
 * @since 1.0.0
 */
@Service
@Slf4j
public class JwtTokenServiceImpl implements IJwtTokenService {

    @Value("${jwt.secret:gomoku-default-secret-key-for-jwt-token-generation-minimum-256-bits}")
    private String secretKey;

    @Value("${jwt.expiration:86400000}") // Default: 24 hours in milliseconds
    private Long expiration;

    private SecretKey signingKey;

    /**
     * Initialize signing key after properties are injected
     */
    @PostConstruct
    public void init() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("JWT signing key initialized successfully");
    }

    @Override
    public String generateToken(Long userId, String email, String nickname, String refreshToken) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);
        claims.put("nickname", nickname);
        claims.put("refreshToken", refreshToken);

        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        String token = Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(signingKey)
                .compact();

        log.debug("Generated JWT token for userId={}, expiresAt={}", userId, expirationDate);
        return token;
    }

    @Override
    public Long verifyToken(String token) {
        try {
            Claims claims = parseClaims(token);

            // Check expiration
            if (claims.getExpiration().before(new Date())) {
                log.warn("Token expired");
                return null;
            }

            Long userId = claims.get("userId", Long.class);
            log.debug("Token verified successfully for userId={}", userId);
            return userId;
        } catch (Exception e) {
            log.error("Token verification failed", e);
            return null;
        }
    }

    @Override
    public String extractRefreshToken(String token) {
        try {
            Claims claims = parseClaims(token);
            String refreshToken = claims.get("refreshToken", String.class);
            log.debug("Extracted refresh token from JWT");
            return refreshToken;
        } catch (Exception e) {
            log.error("Failed to extract refresh token from JWT", e);
            return null;
        }
    }

    /**
     * Parse token and extract claims
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
