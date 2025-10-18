package com.goody.nus.se.gomoku.gomoku.room.Service;

import com.goody.nus.se.gomoku.gomoku.api.request.JoinRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.LeaveRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.JoinRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.response.LeaveRoomResponse;

public interface RoomCodeService {
    String createRoom();

    JoinRoomResponse joinRoom(JoinRoomRequest request, String playerId);

    LeaveRoomResponse leaveRoom(LeaveRoomRequest request, String playerId);
}
