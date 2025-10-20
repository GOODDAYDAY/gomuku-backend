package com.goody.nus.se.gomoku.common.errorcode;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * common error code
 *
 * @author Goody
 * @version 1.0, 2020/3/11 16:27
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum ErrorCodeEnum {
    /** 成功 */
    OK(0),
    UNKNOWN_ERROR(1),
    BAD_REQUEST(2),
    UNAUTHORIZED(3),
    FORBIDDEN(4),
    METHOD_NOT_ALLOWED(5),
    RETRY(6),
    TIMEOUT(7),
    RATE_LIMITER_EXCEEDED(8),
    INVALID_VERSION(9),
    SERVICE_RATE_LIMITER_EXCEEDED(10),
    VERSION_TOO_LOW(11),
    FUNCTION_PAUSE_TEMPORARY(12),

    // User related errors (10000-11000)
    USER_EMAIL_ALREADY_EXISTS(10000),
    USER_NICKNAME_ALREADY_EXISTS(10001),
    USER_USER_NOT_FOUND(10002),
    USER_ACCOUNT_INACTIVE(10003),
    USER_ACCOUNT_DISABLED(10004),
    USER_ACCOUNT_DELETED(10005),
    USER_INVALID_PASSWORD(10006),
    USER_FAILED_TO_SAVE_USER(10007),
    USER_FAILED_TO_RETRIEVE_USER(10008),
    USER_INVALID_VERIFICATION_CODE(10009),

    // Game related errors (20000-21000)
    GAME_NOT_FOUND(20000),
    PLAYER_NOT_IN_GAME(20001),
    INVALID_GAME_ACTION(20002),
    ;

    private final int errorCode;
}
