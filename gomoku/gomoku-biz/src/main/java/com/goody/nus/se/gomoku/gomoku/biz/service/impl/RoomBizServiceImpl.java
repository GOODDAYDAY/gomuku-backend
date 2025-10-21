package com.goody.nus.se.gomoku.gomoku.biz.service.impl;

import com.goody.nus.se.gomoku.gomoku.api.request.GomokuActionRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.LeaveRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.LeaveRoomResponse;
import com.goody.nus.se.gomoku.gomoku.biz.service.IRoomBizService;
import com.goody.nus.se.gomoku.gomoku.enums.ActionType;
import com.goody.nus.se.gomoku.gomoku.game.service.IGameService;
import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import com.goody.nus.se.gomoku.gomoku.service.interfaces.IGameRoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Room business service implementation
 * Orchestrates room and game module operations
 *
 * @author Claude
 */
@Slf4j
@Service
public class RoomBizServiceImpl implements IRoomBizService {

    @Autowired
    private RoomCodeService roomCodeService;

    @Autowired
    private IGameService gameService;

    @Autowired
    private IGameRoomService gameRoomService;

    /**
     * Leave room and handle game state
     *
     * <p>This method orchestrates:
     * <ol>
     *   <li>Query roomId by room code to check if game is active</li>
     *   <li>If game is active, send a SURRENDER action to the game module</li>
     *   <li>Leave the room in the room module</li>
     * </ol>
     *
     * @param request leave room request containing room code
     * @param playerId player ID who is leaving
     * @return leave room response
     */
    @Override
    public LeaveRoomResponse leaveRoom(LeaveRoomRequest request, String playerId) {
        String roomCode = request.getRoomCode();

        // Step 1: Query roomId to check if game is active (i.e., room is matched)
        Long roomId = gameRoomService.findRoomIdByRoomCode(roomCode);

        // Step 2: If roomId exists, it means two players were matched, so send SURRENDER action
        if (roomId != null) {
            Long playerIdLong = Long.parseLong(playerId);
            GomokuActionRequest surrenderRequest = GomokuActionRequest.builder()
                    .type(ActionType.SURRENDER)
                    .build();

            log.info("[RoomBiz] Player {} leaving room {}, sending SURRENDER action to game module",
                    playerId, roomId);
            gameService.executeAction(roomId, playerIdLong, surrenderRequest);
        }

        // Step 3: Leave the room in the room module
        LeaveRoomResponse response = roomCodeService.leaveRoom(request, playerId);

        log.info("[RoomBiz] Player {} left room {}: {}", playerId, roomCode, response.getStatus());
        return response;
    }
}
