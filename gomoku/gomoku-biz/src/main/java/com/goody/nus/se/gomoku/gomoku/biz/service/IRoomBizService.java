package com.goody.nus.se.gomoku.gomoku.biz.service;

import com.goody.nus.se.gomoku.gomoku.api.request.LeaveRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.LeaveRoomResponse;

/**
 * Room business service interface
 * Orchestrates room and game module operations
 *
 * @author Claude
 */
public interface IRoomBizService {
    /**
     * Leave room and handle game state
     *
     * <p>This method orchestrates:
     * <ol>
     *   <li>Leaving the room in the room module</li>
     *   <li>Sending a SURRENDER action to the game module if the game is active</li>
     * </ol>
     *
     * @param request leave room request containing room code
     * @param playerId player ID who is leaving
     * @return leave room response
     */
    LeaveRoomResponse leaveRoom(LeaveRoomRequest request, String playerId);
}
