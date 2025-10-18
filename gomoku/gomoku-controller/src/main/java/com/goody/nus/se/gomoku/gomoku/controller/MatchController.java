package com.goody.nus.se.gomoku.gomoku.controller;

import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.MatchResponse;
import com.goody.nus.se.gomoku.gomoku.matching.service.IMatchBizService;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;

@RestController
@RequestMapping("/match")
public class MatchController {
    @Autowired
    private IMatchBizService matchBizService;

    @Autowired
    @Lazy
    private Executor bizThreadPool;

    /**
     * Match the player
     *
     * @author LiYuanXing
     */
    @PostMapping
    public CompletionStage<ApiResult<MatchResponse>> match(@RequestBody MatchRequest request, @RequestHeader("X-User-Id") String userId) {
        return CompletableFuture.supplyAsync(() -> {
            final MatchResponse response = matchBizService.matchAndSave(request, userId);
            return ApiResult.success(response);
        }, bizThreadPool);

    }
}
