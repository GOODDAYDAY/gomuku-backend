package com.goody.nus.se.gomoku.gomoku.matching.service.impl;

import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.MatchResponse;
import com.goody.nus.se.gomoku.gomoku.enums.RoomTypeEnum;
import com.goody.nus.se.gomoku.gomoku.matching.service.IMatchBizService;
import com.goody.nus.se.gomoku.gomoku.matching.service.IMatchService;
import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import com.goody.nus.se.gomoku.gomoku.service.interfaces.IRoomStateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business layer implementation for matching operations
 */
@Service
@Slf4j
public class MatchBizServiceImpl implements IMatchBizService {

    @Autowired
    private IMatchService matchService;

    @Autowired
    private RoomCodeService roomCodeService;

    @Autowired
    private IRoomStateService roomStateService;

    @Override
    public MatchResponse matchAndSave(MatchRequest request, String playerId) {
        // Call matching service to perform matching logic
        MatchResponse response = matchService.match(request, playerId);

        // If matched successfully, save room record to database
        if (!"matched".equals(response.getStatus()) || response.getRoomCode() == null) {
            return response;
        }

        // if players list is invalid, skip saving
        List<String> players = response.getPlayers();
        if (players == null || players.size() != 2) {
            return response;
        }

        String mode = request.getMode();
        RoomTypeEnum roomType = "casual".equalsIgnoreCase(mode) ? RoomTypeEnum.CASUAL : RoomTypeEnum.RANKED;

        Long player1Id = Long.parseLong(players.get(0));
        Long player2Id = Long.parseLong(players.get(1));

        // Step 1: Save room record to MySQL (game_room table)
        Long roomId = roomCodeService.saveRoomRecord(
                response.getRoomCode(),
                player1Id,
                player2Id,
                roomType.getValue()
        );
        response.setRoomId(roomId);

        log.info("[MatchBiz] Saved room record: roomId={}, roomCode={}, player1={}, player2={}, type={}",
                roomId, response.getRoomCode(), player1Id, player2Id, roomType.name());

        // Step 2: Initialize game state in MongoDB (games collection)
        // This ensures that when clients query game state, the document already exists
        roomStateService.initializeGameState(roomId, player1Id, player2Id);
        log.info("[MatchBiz] Initialized game state in MongoDB: roomId={}", roomId);

        return response;
    }
}
