package com.goody.nus.se.gomoku.gomoku.matching.service;

import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.MatchResponse;

/**
 * Business layer service for matching operations
 * Orchestrates matching and room persistence
 */
public interface IMatchBizService {
    /**
     * Match player and save room record if matched successfully
     *
     * @param request match request containing mode (casual/ranked)
     * @param playerId player ID
     * @return match response
     */
    MatchResponse matchAndSave(MatchRequest request, String playerId);
}
