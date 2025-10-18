package com.goody.nus.se.gomoku.gomoku.room.Service;

import com.goody.nus.se.gomoku.gomoku.api.reponse.JoinRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.JoinRoomRequest;

public interface RoomCodeService {
    String createRoom();
    JoinRoomResponse joinRoom(JoinRoomRequest request, String playerId);
}
