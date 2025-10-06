package com.goody.nus.se.gomoku.user.biz.service.impl;

import com.goody.nus.se.gomoku.common.exception.BizException;
import com.goody.nus.se.gomoku.common.valuechecker.ValueCheckerReentrantThreadLocal;
import com.goody.nus.se.gomoku.user.api.reponse.UserLoginResponse;
import com.goody.nus.se.gomoku.user.api.reponse.UserRegisterResponse;
import com.goody.nus.se.gomoku.user.api.request.UserLoginRequest;
import com.goody.nus.se.gomoku.user.api.request.UserRegisterRequest;
import com.goody.nus.se.gomoku.user.model.dto.UserDTO;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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

        when(passwordHashService.decryptPassword(anyString())).thenReturn(plainPassword);
        when(passwordHashService.verifyPassword(plainPassword, testUser.getPasswordHash(), testUser.getPasswordSalt()))
                .thenReturn(true);

        UserLoginResponse response = userLoginBizService.login(loginRequest);

        assertNotNull(response);
        assertEquals(testUser.getId(), response.getUserId());
        assertEquals(testUser.getEmail(), response.getEmail());
        assertEquals(testUser.getNickname(), response.getNickname());
        assertNotNull(response.getToken());

        verify(passwordHashService).decryptPassword(loginRequest.getEncryptedPassword());
        verify(passwordHashService).verifyPassword(plainPassword, testUser.getPasswordHash(), testUser.getPasswordSalt());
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
}
