package com.goody.nus.se.gomoku.user.biz.service.impl;

import com.goody.nus.se.gomoku.common.exception.BizException;
import com.goody.nus.se.gomoku.common.valuechecker.ValueCheckerReentrantThreadLocal;
import com.goody.nus.se.gomoku.user.api.reponse.UserLoginResponse;
import com.goody.nus.se.gomoku.user.api.reponse.UserRegisterResponse;
import com.goody.nus.se.gomoku.user.api.reponse.UserResetPasswordResponse;
import com.goody.nus.se.gomoku.user.api.reponse.UserVerifyResponse;
import com.goody.nus.se.gomoku.user.api.request.UserLoginRequest;
import com.goody.nus.se.gomoku.user.api.request.UserRegisterRequest;
import com.goody.nus.se.gomoku.user.api.request.UserResetPasswordRequest;
import com.goody.nus.se.gomoku.user.model.dto.UserDTO;
import com.goody.nus.se.gomoku.user.security.service.IJwtTokenService;
import com.goody.nus.se.gomoku.user.security.service.IPasswordHashService;
import com.goody.nus.se.gomoku.user.security.service.IRsaSecurityService;
import com.goody.nus.se.gomoku.user.service.interfaces.IUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum.USER_FAILED_TO_RETRIEVE_USER;
import static com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum.USER_FAILED_TO_SAVE_USER;
import static com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum.USER_INVALID_PASSWORD;
import static com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum.USER_USER_NOT_FOUND;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test for {@link UserLoginBizServiceImpl}
 *
 * @author Haotian
 * @version 1.0, 2025/10/4
 */
@ExtendWith(MockitoExtension.class)
class UserLoginBizServiceImplTest {

    @Mock
    private IRsaSecurityService rsaSecurityService;

    @Mock
    private IPasswordHashService passwordHashService;

    @Mock
    private IUserService userService;

    @Mock
    private IJwtTokenService jwtTokenService;

    @InjectMocks
    private UserLoginBizServiceImpl userLoginBizService;

    private UserRegisterRequest registerRequest;
    private UserLoginRequest loginRequest;
    private UserDTO testUser;

    @BeforeEach
    void setUp() {
        // Initialize ThreadLocal for ValueChecker
        ValueCheckerReentrantThreadLocal.init();

        registerRequest = UserRegisterRequest.builder()
                .email("test@example.com")
                .nickname("testUser")
                .encryptedPassword("encryptedPassword123")
                .avatarUrl("https://example.com/avatar.jpg")
                .avatarBase64("")
                .country("US")
                .gender((byte) 1)
                .build();

        loginRequest = UserLoginRequest.builder()
                .username("test@example.com")
                .encryptedPassword("encryptedPassword123")
                .build();

        testUser = UserDTO.builder()
                .id(1L)
                .email("test@example.com")
                .nickname("testUser")
                .passwordHash("$2a$12$hashedPassword")
                .passwordSalt("salt123456789")
                .avatarUrl("https://example.com/avatar.jpg")
                .avatarBase64("")
                .country("US")
                .gender((byte) 1)
                .status((byte) 1)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @AfterEach
    void tearDown() {
        ValueCheckerReentrantThreadLocal.clear();
    }

    @Test
    void publicKey_shouldReturnPublicKey() throws Exception {
        String expectedKey = "publicKeyString";
        when(rsaSecurityService.publicKey()).thenReturn(expectedKey);

        String result = userLoginBizService.publicKey();

        assertEquals(expectedKey, result);
        verify(rsaSecurityService).publicKey();
    }

    @Test
    void register_validRequest_shouldReturnUserRegisterResponse() throws Exception {
        // Arrange
        String plainPassword = "Password123!";
        String salt = "generatedSalt123";
        String hashedPassword = "$2a$12$hashedPassword";

        when(passwordHashService.decryptPassword(anyString())).thenReturn(plainPassword);
        when(passwordHashService.generateSalt()).thenReturn(salt);
        when(passwordHashService.hashPassword(plainPassword, salt)).thenReturn(hashedPassword);
        when(userService.save(any(UserDTO.class))).thenReturn(1L);
        when(userService.findByEmail("test@example.com")).thenReturn(testUser);

        // Act
        UserRegisterResponse response = userLoginBizService.register(registerRequest);

        // Assert
        assertNotNull(response);
        assertEquals(testUser.getId(), response.getUserId());
        assertEquals(testUser.getEmail(), response.getEmail());
        assertEquals(testUser.getNickname(), response.getNickname());

        verify(passwordHashService).decryptPassword(registerRequest.getEncryptedPassword());
        verify(passwordHashService).generateSalt();
        verify(passwordHashService).hashPassword(plainPassword, salt);
        verify(userService).save(any(UserDTO.class));
        verify(userService).findByEmail("test@example.com");
    }

    @Test
    void register_invalidPassword_shouldThrowBizException() throws Exception {
        when(passwordHashService.decryptPassword(anyString()))
                .thenThrow(new Exception("Decryption failed"));

        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.register(registerRequest));

        assertEquals(USER_INVALID_PASSWORD, exception.getErrorCode());
        verify(passwordHashService).decryptPassword(registerRequest.getEncryptedPassword());
        verify(userService, never()).save(any());
    }

    @Test
    void register_saveFailed_shouldThrowBizException() throws Exception {
        String plainPassword = "Password123!";
        String salt = "generatedSalt123";
        String hashedPassword = "$2a$12$hashedPassword";

        when(passwordHashService.decryptPassword(anyString())).thenReturn(plainPassword);
        when(passwordHashService.generateSalt()).thenReturn(salt);
        when(passwordHashService.hashPassword(plainPassword, salt)).thenReturn(hashedPassword);
        when(userService.save(any(UserDTO.class))).thenReturn(0L);

        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.register(registerRequest));

        assertEquals(USER_FAILED_TO_SAVE_USER, exception.getErrorCode());
        verify(userService).save(any(UserDTO.class));
    }

    @Test
    void register_retrieveFailed_shouldThrowBizException() throws Exception {
        String plainPassword = "Password123!";
        String salt = "generatedSalt123";
        String hashedPassword = "$2a$12$hashedPassword";

        when(passwordHashService.decryptPassword(anyString())).thenReturn(plainPassword);
        when(passwordHashService.generateSalt()).thenReturn(salt);
        when(passwordHashService.hashPassword(plainPassword, salt)).thenReturn(hashedPassword);
        when(userService.save(any(UserDTO.class))).thenReturn(1L);
        when(userService.findByEmail("test@example.com")).thenReturn(null);

        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.register(registerRequest));

        assertEquals(USER_FAILED_TO_RETRIEVE_USER, exception.getErrorCode());
        verify(userService).findByEmail("test@example.com");
    }

    @Test
    void login_validCredentials_shouldReturnUserLoginResponse() throws Exception {
        // Put user in ThreadLocal before test (simulating ValueChecker behavior)
        ValueCheckerReentrantThreadLocal.put(testUser);

        String plainPassword = "Password123!";
        String jwtToken = "jwt.token.here";

        when(passwordHashService.decryptPassword(anyString())).thenReturn(plainPassword);
        when(passwordHashService.verifyPassword(plainPassword, testUser.getPasswordHash(), testUser.getPasswordSalt()))
                .thenReturn(true);
        when(jwtTokenService.generateToken(testUser.getId(), testUser.getEmail(), testUser.getNickname()))
                .thenReturn(jwtToken);

        UserLoginResponse response = userLoginBizService.login(loginRequest);

        assertNotNull(response);
        assertEquals(testUser.getId(), response.getUserId());
        assertEquals(testUser.getEmail(), response.getEmail());
        assertEquals(testUser.getNickname(), response.getNickname());
        assertEquals(jwtToken, response.getToken());

        verify(passwordHashService).decryptPassword(loginRequest.getEncryptedPassword());
        verify(passwordHashService).verifyPassword(plainPassword, testUser.getPasswordHash(), testUser.getPasswordSalt());
        verify(jwtTokenService).generateToken(testUser.getId(), testUser.getEmail(), testUser.getNickname());
    }

    @Test
    void login_invalidPasswordDecryption_shouldThrowBizException() throws Exception {
        // Put user in ThreadLocal before test (simulating ValueChecker behavior)
        ValueCheckerReentrantThreadLocal.put(testUser);

        when(passwordHashService.decryptPassword(anyString()))
                .thenThrow(new Exception("Decryption failed"));

        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.login(loginRequest));

        assertEquals(USER_INVALID_PASSWORD, exception.getErrorCode());
        verify(passwordHashService).decryptPassword(loginRequest.getEncryptedPassword());
    }

    @Test
    void login_wrongPassword_shouldThrowBizException() throws Exception {
        // Put user in ThreadLocal before test (simulating ValueChecker behavior)
        ValueCheckerReentrantThreadLocal.put(testUser);

        String plainPassword = "WrongPassword123!";

        when(passwordHashService.decryptPassword(anyString())).thenReturn(plainPassword);
        when(passwordHashService.verifyPassword(plainPassword, testUser.getPasswordHash(), testUser.getPasswordSalt()))
                .thenReturn(false);

        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.login(loginRequest));

        assertEquals(USER_INVALID_PASSWORD, exception.getErrorCode());
        verify(passwordHashService).verifyPassword(plainPassword, testUser.getPasswordHash(), testUser.getPasswordSalt());
    }

    @Test
    void register_withMinimalFields_shouldSucceed() throws Exception {
        UserRegisterRequest minimalRequest = UserRegisterRequest.builder()
                .email("minimal@example.com")
                .nickname("minimalUser")
                .encryptedPassword("encryptedPassword")
                .build();

        String plainPassword = "Password123!";
        String salt = "generatedSalt123";
        String hashedPassword = "$2a$12$hashedPassword";

        UserDTO minimalUser = UserDTO.builder()
                .id(2L)
                .email("minimal@example.com")
                .nickname("minimalUser")
                .passwordHash(hashedPassword)
                .passwordSalt(salt)
                .avatarUrl("")
                .avatarBase64("")
                .country("")
                .gender((byte) 0)
                .status((byte) 1)
                .createdAt(LocalDateTime.now())
                .build();

        when(passwordHashService.decryptPassword(anyString())).thenReturn(plainPassword);
        when(passwordHashService.generateSalt()).thenReturn(salt);
        when(passwordHashService.hashPassword(plainPassword, salt)).thenReturn(hashedPassword);
        when(userService.save(any(UserDTO.class))).thenReturn(2L);
        when(userService.findByEmail("minimal@example.com")).thenReturn(minimalUser);

        UserRegisterResponse response = userLoginBizService.register(minimalRequest);

        assertNotNull(response);
        assertEquals(minimalUser.getId(), response.getUserId());
        assertEquals("", response.getCountry());
        assertEquals((byte) 0, response.getGender());
    }

    // ==================== Verify Token Tests ====================

    @Test
    void verify_withValidToken_shouldReturnValidResponse() {
        // Given
        String token = "valid.jwt.token";
        Long userId = 12345L;

        when(jwtTokenService.verifyToken(token)).thenReturn(userId);
        when(userService.findById(userId)).thenReturn(testUser);

        // When
        UserVerifyResponse response = userLoginBizService.verify(token);

        // Then
        assertNotNull(response);
        assertTrue(response.getValid());
        assertEquals(testUser.getId(), response.getUserId());
        assertEquals(testUser.getEmail(), response.getEmail());
        assertEquals(testUser.getNickname(), response.getNickname());

        verify(jwtTokenService).verifyToken(token);
        verify(userService).findById(userId);
    }

    @Test
    void verify_withBearerPrefix_shouldStripPrefixAndVerify() {
        // Given
        String bearerToken = "Bearer valid.jwt.token";
        String token = "valid.jwt.token";
        Long userId = 12345L;

        when(jwtTokenService.verifyToken(token)).thenReturn(userId);
        when(userService.findById(userId)).thenReturn(testUser);

        // When
        UserVerifyResponse response = userLoginBizService.verify(bearerToken);

        // Then
        assertNotNull(response);
        assertTrue(response.getValid());
        assertEquals(testUser.getId(), response.getUserId());

        verify(jwtTokenService).verifyToken(token);
        verify(userService).findById(userId);
    }

    @Test
    void verify_withNullToken_shouldReturnInvalidResponse() {
        // When
        UserVerifyResponse response = userLoginBizService.verify(null);

        // Then
        assertNotNull(response);
        assertFalse(response.getValid());

        verify(jwtTokenService, never()).verifyToken(anyString());
        verify(userService, never()).findById(anyLong());
    }

    @Test
    void verify_withEmptyToken_shouldReturnInvalidResponse() {
        // When
        UserVerifyResponse response = userLoginBizService.verify("");

        // Then
        assertNotNull(response);
        assertFalse(response.getValid());

        verify(jwtTokenService, never()).verifyToken(anyString());
        verify(userService, never()).findById(anyLong());
    }

    @Test
    void verify_withInvalidToken_shouldReturnInvalidResponse() {
        // Given
        String invalidToken = "invalid.jwt.token";

        when(jwtTokenService.verifyToken(invalidToken)).thenReturn(null);

        // When
        UserVerifyResponse response = userLoginBizService.verify(invalidToken);

        // Then
        assertNotNull(response);
        assertFalse(response.getValid());

        verify(jwtTokenService).verifyToken(invalidToken);
        verify(userService, never()).findById(anyLong());
    }

    @Test
    void verify_withValidTokenButUserNotFound_shouldReturnInvalidResponse() {
        // Given
        String token = "valid.jwt.token";
        Long userId = 99999L;

        when(jwtTokenService.verifyToken(token)).thenReturn(userId);
        when(userService.findById(userId)).thenReturn(null);

        // When
        UserVerifyResponse response = userLoginBizService.verify(token);

        // Then
        assertNotNull(response);
        assertFalse(response.getValid());

        verify(jwtTokenService).verifyToken(token);
        verify(userService).findById(userId);
    }

    @Test
    void verify_withValidTokenAndUserExists_shouldReturnUserFromDatabase() {
        // Given - user info in database is different from token
        String token = "valid.jwt.token";
        Long userId = 12345L;

        UserDTO updatedUser = UserDTO.builder()
                .id(userId)
                .email("updated@example.com")
                .nickname("updatedNickname")
                .passwordHash("$2a$12$hashedPassword")
                .passwordSalt("salt123456789")
                .avatarUrl("https://example.com/new-avatar.jpg")
                .status((byte) 1)
                .createdAt(LocalDateTime.now())
                .build();

        when(jwtTokenService.verifyToken(token)).thenReturn(userId);
        when(userService.findById(userId)).thenReturn(updatedUser);

        // When
        UserVerifyResponse response = userLoginBizService.verify(token);

        // Then - should return data from database, not from token
        assertNotNull(response);
        assertTrue(response.getValid());
        assertEquals(updatedUser.getId(), response.getUserId());
        assertEquals(updatedUser.getEmail(), response.getEmail());
        assertEquals(updatedUser.getNickname(), response.getNickname());

        verify(jwtTokenService).verifyToken(token);
        verify(userService).findById(userId);
    }

    // ==================== Reset Password Tests ====================

    @Test
    void resetPassword_withValidUserIdAndPassword_shouldSucceed() throws Exception {
        // Given
        Long userId = 1L;
        UserResetPasswordRequest request = UserResetPasswordRequest.builder()
                .encryptedNewPassword("encryptedNewPassword123")
                .build();

        String plainNewPassword = "NewPassword123!";
        String newSalt = "newGeneratedSalt456";
        String newPasswordHash = "$2a$12$newHashedPassword";

        when(userService.findById(userId)).thenReturn(testUser);
        when(passwordHashService.decryptPassword(request.getEncryptedNewPassword()))
                .thenReturn(plainNewPassword);
        when(passwordHashService.generateSalt()).thenReturn(newSalt);
        when(passwordHashService.hashPassword(plainNewPassword, newSalt)).thenReturn(newPasswordHash);
        when(userService.update(any(UserDTO.class))).thenReturn(1);

        // When
        UserResetPasswordResponse response = userLoginBizService.resetPassword(userId, request);

        // Then
        assertNotNull(response);
        assertEquals(testUser.getEmail(), response.getEmail());
        assertEquals("Password reset successfully", response.getMessage());

        verify(userService).findById(userId);
        verify(passwordHashService).decryptPassword(request.getEncryptedNewPassword());
        verify(passwordHashService).generateSalt();
        verify(passwordHashService).hashPassword(plainNewPassword, newSalt);
        verify(userService).update(any(UserDTO.class));
    }

    @Test
    void resetPassword_withNonExistentUser_shouldThrowBizException() throws Exception {
        // Given
        Long userId = 999L;
        UserResetPasswordRequest request = UserResetPasswordRequest.builder()
                .encryptedNewPassword("encryptedNewPassword123")
                .build();

        when(userService.findById(userId)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.resetPassword(userId, request));

        assertEquals(USER_USER_NOT_FOUND, exception.getErrorCode());
        verify(userService).findById(userId);
        verify(passwordHashService, never()).decryptPassword(anyString());
        verify(userService, never()).update(any(UserDTO.class));
    }

    @Test
    void resetPassword_withInvalidPasswordDecryption_shouldThrowBizException() throws Exception {
        // Given
        Long userId = 1L;
        UserResetPasswordRequest request = UserResetPasswordRequest.builder()
                .encryptedNewPassword("invalidEncryptedPassword")
                .build();

        when(userService.findById(userId)).thenReturn(testUser);
        when(passwordHashService.decryptPassword(request.getEncryptedNewPassword()))
                .thenThrow(new Exception("Decryption failed"));

        // When & Then
        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.resetPassword(userId, request));

        assertEquals(USER_INVALID_PASSWORD, exception.getErrorCode());
        verify(userService).findById(userId);
        verify(passwordHashService).decryptPassword(request.getEncryptedNewPassword());
        verify(userService, never()).update(any(UserDTO.class));
    }

    @Test
    void resetPassword_withUpdateFailure_shouldThrowBizException() throws Exception {
        // Given
        Long userId = 1L;
        UserResetPasswordRequest request = UserResetPasswordRequest.builder()
                .encryptedNewPassword("encryptedNewPassword123")
                .build();

        String plainNewPassword = "NewPassword123!";
        String newSalt = "newGeneratedSalt456";
        String newPasswordHash = "$2a$12$newHashedPassword";

        when(userService.findById(userId)).thenReturn(testUser);
        when(passwordHashService.decryptPassword(request.getEncryptedNewPassword()))
                .thenReturn(plainNewPassword);
        when(passwordHashService.generateSalt()).thenReturn(newSalt);
        when(passwordHashService.hashPassword(plainNewPassword, newSalt)).thenReturn(newPasswordHash);
        when(userService.update(any(UserDTO.class))).thenReturn(0);

        // When & Then
        BizException exception = assertThrows(BizException.class,
                () -> userLoginBizService.resetPassword(userId, request));

        assertEquals(USER_FAILED_TO_SAVE_USER, exception.getErrorCode());
        verify(userService).findById(userId);
        verify(passwordHashService).decryptPassword(request.getEncryptedNewPassword());
        verify(passwordHashService).generateSalt();
        verify(passwordHashService).hashPassword(plainNewPassword, newSalt);
        verify(userService).update(any(UserDTO.class));
    }

    @Test
    void resetPassword_shouldGenerateNewSaltAndHash() throws Exception {
        // Given
        Long userId = 1L;
        UserResetPasswordRequest request = UserResetPasswordRequest.builder()
                .encryptedNewPassword("encryptedNewPassword123")
                .build();

        String plainNewPassword = "NewPassword123!";
        String newSalt = "completelynewsalt789";
        String newPasswordHash = "$2a$12$totallyNewHash";

        when(userService.findById(userId)).thenReturn(testUser);
        when(passwordHashService.decryptPassword(request.getEncryptedNewPassword()))
                .thenReturn(plainNewPassword);
        when(passwordHashService.generateSalt()).thenReturn(newSalt);
        when(passwordHashService.hashPassword(plainNewPassword, newSalt)).thenReturn(newPasswordHash);
        when(userService.update(any(UserDTO.class))).thenReturn(1);

        // When
        UserResetPasswordResponse response = userLoginBizService.resetPassword(userId, request);

        // Then
        assertNotNull(response);

        // Verify that new salt was generated (not reusing old one)
        verify(passwordHashService).generateSalt();

        // Verify that password was hashed with the NEW salt
        verify(passwordHashService).hashPassword(plainNewPassword, newSalt);

        // Verify update was called with new values
        verify(userService).update(any(UserDTO.class));
    }
}
