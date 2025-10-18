package com.goody.nus.se.gomoku.user.api.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User reset password request
 * Note: Token validation is already done on the frontend, userId comes from X-USER-ID header
 *
 * @author HaoTian
 * @version 1.0, 2025/10/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResetPasswordRequest {

    /**
     * New password (RSA encrypted from client)
     */
    @NotBlank(message = "New password cannot be blank")
    private String encryptedNewPassword;

    /**
     * Verification code sent to user's email
     */
    private String verificationCode;
}
