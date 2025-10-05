package com.goody.nus.se.gomoku.gomoku.api.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JoinRoomRequest {
    private String roomCode;
    private String playerId;
}
