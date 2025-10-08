package com.goody.nus.se.gomoku.user.biz.service;

import com.goody.nus.se.gomoku.user.api.reponse.UserLoginResponse;
import com.goody.nus.se.gomoku.user.api.reponse.UserRegisterResponse;
import com.goody.nus.se.gomoku.user.api.reponse.UserVerifyResponse;
import com.goody.nus.se.gomoku.user.api.request.UserLoginRequest;
import com.goody.nus.se.gomoku.user.api.request.UserRegisterRequest;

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

    /**
     * Register a new user
     *
     * @param request user registration request
     * @return user registration response
     */
    UserRegisterResponse register(UserRegisterRequest request);

    /**
     * User login
     *
     * @param request user login request
     * @return user login response
     */
    UserLoginResponse login(UserLoginRequest request);

    /**
     * Verify JWT token
     *
     * @param token JWT token from Authorization header
     * @return user verify response with user info
     */
    UserVerifyResponse verify(String token);
}
