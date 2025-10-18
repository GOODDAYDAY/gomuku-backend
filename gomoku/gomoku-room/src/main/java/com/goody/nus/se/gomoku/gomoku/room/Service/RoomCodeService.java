package com.goody.nus.se.gomoku.gomoku.room.Service;

import com.goody.nus.se.gomoku.gomoku.api.reponse.JoinRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.reponse.LeaveRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.JoinRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.LeaveRoomRequest;

public interface RoomCodeService {
    String createRoom();
    JoinRoomResponse joinRoom(JoinRoomRequest request, String playerId);
    LeaveRoomResponse leaveRoom(LeaveRoomRequest request);
}
