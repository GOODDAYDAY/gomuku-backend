package com.goody.nus.se.gomoku.ranking.biz;

import com.goody.nus.se.gomoku.ranking.api.request.SettleMatchRequest;
import com.goody.nus.se.gomoku.ranking.api.response.LeaderboardEntryResponse;
import com.goody.nus.se.gomoku.ranking.api.response.LeaderboardPageResponse;
import com.goody.nus.se.gomoku.ranking.api.response.MatchRecordResponse;
import com.goody.nus.se.gomoku.ranking.api.response.PlayerProfileResponse;

import java.util.List;

/**
 * Ranking Service Interface
 * Author: chengmuqin
 * @version 1.1, 2025/10/20
 */
public interface RankingService {

    /**
     * Settle a completed match (calculate score, exp, level, etc.)
     */
    void settleMatch(SettleMatchRequest request);

    /**
     * Get a player's profile (level, exp, win rate, etc.)
     */
    PlayerProfileResponse getPlayerProfile(Long userId);

    /**
     * LEGACY: Get leaderboard without user context (used by older front-end)
     * e.g. return top 50 players only
     */
    @Deprecated // ✅ 标记为旧接口
    List<LeaderboardEntryResponse> getLeaderboard(String scope, int page, int size);

    /**
     * ✅ Recommended: Get leaderboard + include current user's own rank info
     * @param scope   DAILY / MONTHLY / SEASONAL / TOTAL
     * @param page
     * @param size
     * @param userId  current logged-in user's id for `me` block
     */
    LeaderboardPageResponse getLeaderboard(String scope, int page, int size, Long userId);

    /**
     * Get player's match history (for showing in profile)
     */
    List<MatchRecordResponse> getMatchHistory(Long userId, String modeType, int page, int size);
}
