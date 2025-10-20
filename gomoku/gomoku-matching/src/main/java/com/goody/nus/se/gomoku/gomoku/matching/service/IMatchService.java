package com.goody.nus.se.gomoku.gomoku.matching.service;

import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.MatchResponse;

public interface IMatchService {
    MatchResponse match(MatchRequest request, String userId);

    /**
     * Find which queue the player is currently in
     *
     * @param playerId the player ID to search for
     * @return match mode ("casual" or "ranked") if found, null otherwise
     */
    String findPlayerQueue(String playerId);
}
