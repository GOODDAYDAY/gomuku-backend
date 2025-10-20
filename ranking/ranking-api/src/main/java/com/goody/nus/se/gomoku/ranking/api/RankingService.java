package com.goody.nus.se.gomoku.ranking.api;

import com.goody.nus.se.gomoku.ranking.api.request.SettleMatchRequest;
import com.goody.nus.se.gomoku.ranking.api.response.LeaderboardEntryResponse;
import com.goody.nus.se.gomoku.ranking.api.response.MatchRecordResponse;
import com.goody.nus.se.gomoku.ranking.api.response.PlayerProfileResponse;

import java.util.List;


public interface RankingService {
    /**
     * Settle a completed match (calculate score, exp, level, etc.).
     * @param request match information
     */
    void settleMatch(SettleMatchRequest request);

    /**
     * Get a player's profile (level, exp, win rate, etc.)
     */
    PlayerProfileResponse getPlayerProfile(Long userId);

    /**
     * Get leaderboard of a specific time period (daily / monthly / season / total)
     */
    List<LeaderboardEntryResponse> getLeaderboard(String scope, int page, int size);

    /**
     * Get player match history (for showing in profile)
     */
    List<MatchRecordResponse> getMatchHistory(Long userId, String modeType, int page, int size);
}
