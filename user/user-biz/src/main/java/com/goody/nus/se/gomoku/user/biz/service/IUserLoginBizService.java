package com.goody.nus.se.gomoku.user.biz.service;

/**
 * user login biz service
 *
 * @author Haotian
 * @version 1.0, 2025/10/3
 */
public interface IUserLoginBizService {

    /**
     * get user public key for client to encrypt password
     *
     * @return public key
     */
    String publicKey();
}
