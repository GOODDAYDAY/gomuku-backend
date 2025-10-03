package com.goody.nus.se.gomoku.user.biz.service.impl;

import com.goody.nus.se.gomoku.common.exception.BizException;
import com.goody.nus.se.gomoku.user.biz.service.IUserLoginBizService;
import com.goody.nus.se.gomoku.user.security.service.IRsaSecurityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum.UNKNOWN_ERROR;

/**
 * {@link IUserLoginBizService} impl
 *
 * @author Haotian
 * @version 1.0, 2025/10/3
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserLoginBizServiceImpl implements IUserLoginBizService {

    private final IRsaSecurityService rsaSecurityService;

    @Override
    public String publicKey() {
        try {
            return this.rsaSecurityService.publicKey();
        } catch (Exception e) {
            log.warn("Failed to get public key", e);
            throw new BizException(UNKNOWN_ERROR);
        }
    }
}
