package com.goody.nus.se.gomoku.user.security.service.impl;

import com.goody.nus.se.gomoku.user.security.service.IJwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Test class for JwtTokenServiceImpl
 *
 * @author Goody
 * @version 1.0, 2025/10/8
 */
class JwtTokenServiceImplTest {

    private IJwtTokenService jwtTokenService;

    @BeforeEach
    void setUp() {
        JwtTokenServiceImpl service = new JwtTokenServiceImpl();

        // Inject property values using ReflectionTestUtils
        ReflectionTestUtils.setField(service, "secretKey", "gomoku-test-secret-key-for-jwt-token-generation-minimum-256-bits-required");
        ReflectionTestUtils.setField(service, "expiration", 3600000L); // 1 hour

        // Manually invoke @PostConstruct method
        service.init();

        this.jwtTokenService = service;
    }

    @Test
    void generateToken_ShouldReturnValidToken() {
        // Given
        Long userId = 123456L;
        String email = "test@example.com";
        String nickname = "testuser";

        // When
        String token = jwtTokenService.generateToken(userId, email, nickname);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(3, token.split("\\.").length); // JWT has 3 parts separated by dots
    }

    @Test
    void verifyToken_WithValidToken_ShouldReturnUserId() {
        // Given
        Long userId = 123456L;
        String email = "test@example.com";
        String nickname = "testuser";
        String token = jwtTokenService.generateToken(userId, email, nickname);

        // When
        Long verifiedUserId = jwtTokenService.verifyToken(token);

        // Then
        assertNotNull(verifiedUserId);
        assertEquals(userId, verifiedUserId);
    }

    @Test
    void verifyToken_WithInvalidToken_ShouldReturnNull() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        Long userId = jwtTokenService.verifyToken(invalidToken);

        // Then
        assertNull(userId);
    }

    @Test
    void verifyToken_WithExpiredToken_ShouldReturnNull() throws InterruptedException {
        // Given - create service with very short expiration
        JwtTokenServiceImpl service = new JwtTokenServiceImpl();
        ReflectionTestUtils.setField(service, "secretKey",
                "gomoku-test-secret-key-for-jwt-token-generation-minimum-256-bits-required");
        ReflectionTestUtils.setField(service, "expiration", 1L); // 1 millisecond
        service.init();

        Long userId = 123456L;
        String token = service.generateToken(userId, "test@example.com", "testuser");

        // Wait for token to expire
        Thread.sleep(10);

        // When
        Long verifiedUserId = service.verifyToken(token);

        // Then
        assertNull(verifiedUserId);
    }

    @Test
    void verifyToken_WithNullToken_ShouldReturnNull() {
        // When
        Long userId = jwtTokenService.verifyToken(null);

        // Then
        assertNull(userId);
    }

    @Test
    void verifyToken_WithEmptyToken_ShouldReturnNull() {
        // When
        Long userId = jwtTokenService.verifyToken("");

        // Then
        assertNull(userId);
    }

    @Test
    void generateToken_WithDifferentUsers_ShouldGenerateDifferentTokens() {
        // Given
        Long userId1 = 123456L;
        Long userId2 = 789012L;

        // When
        String token1 = jwtTokenService.generateToken(userId1, "user1@example.com", "user1");
        String token2 = jwtTokenService.generateToken(userId2, "user2@example.com", "user2");

        // Then
        assertNotEquals(token1, token2);

        // Verify each token returns correct userId
        assertEquals(userId1, jwtTokenService.verifyToken(token1));
        assertEquals(userId2, jwtTokenService.verifyToken(token2));
    }

    @Test
    void verifyToken_AfterTokenGeneration_ShouldMaintainConsistency() {
        // Given
        Long userId = 999888777L;
        String email = "consistency@example.com";
        String nickname = "consistencytest";

        // When
        String token = jwtTokenService.generateToken(userId, email, nickname);
        Long verifiedUserId1 = jwtTokenService.verifyToken(token);
        Long verifiedUserId2 = jwtTokenService.verifyToken(token);

        // Then
        assertEquals(userId, verifiedUserId1);
        assertEquals(userId, verifiedUserId2);
        assertEquals(verifiedUserId1, verifiedUserId2);
    }
}
