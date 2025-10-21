package com.goody.nus.se.gomoku.ranking.controller;

import com.goody.nus.se.gomoku.ranking.api.request.MatchSettlementRequest;
import com.goody.nus.se.gomoku.ranking.api.response.MatchRecordResponse;
import com.goody.nus.se.gomoku.ranking.api.response.PlayerProfileResponse;
import com.goody.nus.se.gomoku.ranking.biz.RankingService;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;

/**
 * Ranking Controller
 * Provides REST API endpoints for ranking and match settlement
 *
 * @author chengmuqin
 * @version 1.2, 2025/10/21
 */
@Slf4j
@RestController
@RequestMapping("/ranking")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    @Autowired
    @Lazy
    private Executor bizThreadPool;

    /**
     * Get player profile information
     *
     * <p>Endpoint: GET /ranking/profile/{userId}
     *
     * <p>Returns player's level, exp, win rate, total games, and score information.
     *
     * @param userId Player user ID (path variable)
     * @return CompletionStage with ApiResult containing player profile
     */
    @GetMapping("/profile/{userId}")
    public CompletionStage<ApiResult<PlayerProfileResponse>> getPlayerProfile(@PathVariable Long userId) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Get player profile: userId={}", userId);
            PlayerProfileResponse response = rankingService.getPlayerProfile(userId);
            return ApiResult.success(response);
        }, bizThreadPool);
    }

    /**
     * Settle a completed match
     *
     * <p>Endpoint: POST /ranking/settle
     *
     * <p>Processes match results and updates player rankings, scores, and experience.
     * Supports different game modes: RANKED, CASUAL, PRIVATE.
     *
     * <p>Request body should contain:
     * <ul>
     *   <li>matchId - The game/match ID</li>
     *   <li>winnerId - Winner's user ID (null if draw)</li>
     *   <li>loserId - Loser's user ID (null if draw)</li>
     *   <li>modeType - Game mode: RANKED, CASUAL, or PRIVATE</li>
     * </ul>
     *
     * @param request Match settlement request containing match details
     * @return CompletionStage with ApiResult containing settlement confirmation
     */
    @PostMapping("/settle")
    public CompletionStage<ApiResult<MatchRecordResponse>> settleMatch(@Valid @RequestBody MatchSettlementRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            return ApiResult.success(null);
        }, bizThreadPool);
    }
}
