package com.goody.nus.se.gomoku.ranking.controller;

import com.goody.nus.se.gomoku.ranking.api.request.MatchSettlementRequest;
import com.goody.nus.se.gomoku.ranking.api.response.*;
import com.goody.nus.se.gomoku.ranking.biz.RankingService;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
     * Get comprehensive player profile
     *
     * <p>Endpoint: GET /ranking/profile/{userId}
     *
     * <p>Returns player's comprehensive information including:
     * <ul>
     *   <li>Basic info: level, exp, win rate, total games</li>
     *   <li>Progress: exp to next level, progress percentage</li>
     *   <li>Scores: current scores across all leaderboards (DAILY, MONTHLY, SEASONAL, TOTAL)</li>
     *   <li>Ranks: current ranks in all active leaderboards with position and total players</li>
     * </ul>
     *
     * @param userId Player user ID (path variable)
     * @return CompletionStage with ApiResult containing comprehensive player profile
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
    public CompletionStage<ApiResult<MatchSettlementResponse>> settleMatch(@Valid @RequestBody MatchSettlementRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Settle match: matchId={}, winnerId={}, loserId={}, modeType={}",
                    request.getMatchId(), request.getWinnerId(),
                    request.getLoserId(), request.getModeType());

            // TODO: Implement actual settlement logic in biz layer
            // Call rankingService to process settlement and build response with player rewards

            MatchSettlementResponse response = MatchSettlementResponse.builder()
                    .matchId(request.getMatchId())
                    .modeType(request.getModeType())
                    .winnerId(request.getWinnerId())
                    .loserId(request.getLoserId())
                    .timestamp(System.currentTimeMillis())
                    // TODO: Add actual player rewards from settlement calculation
                    .build();

            return ApiResult.success(response);
        }, bizThreadPool);
    }

    /**
     * Get ranking rules configuration
     *
     * <p>Endpoint: GET /ranking/rules
     *
     * <p>Returns all ranking rules including:
     * <ul>
     *   <li>Experience rules: exp rewards for different game modes and results</li>
     *   <li>Score rules: score changes for ranked matches</li>
     *   <li>Level thresholds: exp required for each level</li>
     *   <li>Leaderboard configs: active leaderboard periods and types</li>
     * </ul>
     *
     * <p>Frontend can use this data to:
     * - Display expected rewards before match ends
     * - Show "You will gain +50 exp, +25 score if you win"
     * - Calculate progress bars and level-up predictions
     *
     * @return CompletionStage with ApiResult containing complete ranking rules
     */
    @GetMapping("/rules")
    public CompletionStage<ApiResult<RankingRulesResponse>> getRankingRules() {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Get ranking rules");
            RankingRulesResponse response = rankingService.getRankingRules();
            return ApiResult.success(response);
        }, bizThreadPool);
    }

    /**
     * Get leaderboard
     *
     * <p>Endpoint: GET /ranking/leaderboard
     *
     * <p>Returns top players in specified leaderboard with optional current user rank.
     *
     * @param scope  Leaderboard type (DAILY, MONTHLY, SEASONAL)
     * @param page   Page number (1-based)
     * @param size   Page size
     * @param userId Current user ID (optional, for including user's own rank)
     * @return CompletionStage with ApiResult containing leaderboard data
     */
    @GetMapping("/leaderboard")
    public CompletionStage<ApiResult<LeaderboardPageResponse>> getLeaderboard(@RequestParam String scope,
                                                                              @RequestParam(defaultValue = "1") int page,
                                                                              @RequestParam(defaultValue = "50") int size,
                                                                              @RequestParam(required = false) Long userId) {
        return CompletableFuture.supplyAsync(() -> {
            log.info("Get leaderboard: scope={}, page={}, size={}, userId={}", scope, page, size, userId);
            LeaderboardPageResponse response = rankingService.getLeaderboard(scope, page, size, userId);
            return ApiResult.success(response);
        }, bizThreadPool);
    }
}
