package com.goody.nus.se.gomoku.ranking.controller;

import com.goody.nus.se.gomoku.ranking.api.reponse.DeleteMeLaterResponse;
import com.goody.nus.se.gomoku.ranking.api.request.DeleteMeLaterRequest;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;

/**
 * TODO
 *
 * @author Goody
 * @version 1.0, 2023/5/12
 * @since 1.0.0
 */
@RestController
@RequestMapping("/delete-me-later")
@RequiredArgsConstructor
public class DeleteMeLaterController {

    @Autowired
    @Lazy
    private Executor bizThreadPool;

    @PostMapping("/delete-me")
    public CompletionStage<ApiResult<DeleteMeLaterResponse>> query1(@RequestBody DeleteMeLaterRequest form) {
        return CompletableFuture.supplyAsync(() -> {
            final DeleteMeLaterResponse response = new DeleteMeLaterResponse(form.getIdOkay());
            return ApiResult.success(response);
        }, bizThreadPool);
    }
}
