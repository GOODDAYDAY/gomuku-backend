package com.goody.nus.se.gomoku.user.controller.controller;

import com.goody.nus.se.gomoku.user.biz.service.IUserLoginBizService;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;

/**
 * user login controller
 *
 * @author Goody
 * @version 1.0, 2023/5/12
 * @since 1.0.0
 */
@RestController
@RequiredArgsConstructor
public class UserLoginController {

    private final IUserLoginBizService userLoginBizService;

    @Autowired
    @Lazy
    private Executor bizThreadPool;

    @GetMapping("/public-key")
    public CompletionStage<ApiResult<String>> publicKey() {
        return CompletableFuture.supplyAsync(() -> {
            final String publicKey = userLoginBizService.publicKey();
            return ApiResult.success(publicKey);
        }, bizThreadPool);
    }
}
