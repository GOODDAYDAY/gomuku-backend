package com.goody.nus.se.gomoku.gomoku.model.dao.room;

public interface RoomCodeDao {
     void createRoomCode(String roomCode, int ttlMinutes);
     boolean exists(String roomCode);
}
