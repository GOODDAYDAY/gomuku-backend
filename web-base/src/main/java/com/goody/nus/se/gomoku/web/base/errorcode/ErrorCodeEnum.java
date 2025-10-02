package com.goody.nus.se.gomoku.web.base.errorcode;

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
    ;

    private final int errorCode;
}
