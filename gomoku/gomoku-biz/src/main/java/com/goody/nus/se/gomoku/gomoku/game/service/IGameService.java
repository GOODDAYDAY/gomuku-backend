package com.goody.nus.se.gomoku.gomoku.game.service;

import com.goody.nus.se.gomoku.gomoku.api.request.GomokuActionRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.GameStateResponse;

/**
 * Game service interface
 */
public interface IGameService {

    /**
     * Execute game action
     *
     * @param roomId   Room ID
     * @param playerId Player ID
     * @param request  Action request
     * @return Game state response
     */
    GameStateResponse executeAction(Long roomId, Long playerId, GomokuActionRequest request);

    /**
     * Query game state
     *
     * @param roomId   Room ID
     * @param playerId Player ID
     * @return Game state response
     */
    GameStateResponse getState(Long roomId, Long playerId);
}
