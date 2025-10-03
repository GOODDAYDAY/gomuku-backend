package com.goody.nus.se.gomoku.gomoku.model.dao.room;

public interface RoomDao {
     void createRoomCode(String roomCode, int ttlMinutes);
}
