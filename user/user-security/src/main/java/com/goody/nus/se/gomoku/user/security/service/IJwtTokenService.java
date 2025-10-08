package com.goody.nus.se.gomoku.user.security.service;

/**
 * JWT Token Service Interface
 *
 * @author Goody
 * @version 1.0, 2025/10/8
 * @since 1.0.0
 */
public interface IJwtTokenService {

    /**
     * Generate JWT token for user
     *
     * @param userId   user ID
     * @param email    user email
     * @param nickname user nickname
     * @return JWT token
     */
    String generateToken(Long userId, String email, String nickname);

    /**
     * Verify JWT token and extract user ID
     *
     * @param token JWT token
     * @return user ID if valid, null if invalid
     */
    Long verifyToken(String token);
}
