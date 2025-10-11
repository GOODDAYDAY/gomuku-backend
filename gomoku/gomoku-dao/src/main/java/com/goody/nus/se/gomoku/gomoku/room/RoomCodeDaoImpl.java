package com.goody.nus.se.gomoku.gomoku.room;

import com.goody.nus.se.gomoku.redis.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.TimeUnit;


@Repository
public class RoomCodeDaoImpl implements RoomCodeDao {
    @Autowired
    private RedisService redisService;

    private static final String ROOM_KEY_PREFIX = "room:";
    @Override
    public void createRoomCode(String roomCode, int ttlMinutes) {
        redisService.set(ROOM_KEY_PREFIX + roomCode, "active", ttlMinutes, TimeUnit.MINUTES);
    }

    @Override
    public boolean exists(String roomCode) {
        return redisService.exists(ROOM_KEY_PREFIX + roomCode);
    }

    @Override
    public List<String> getPlayersByRoom(String roomCode) {
        return redisService.lRange(ROOM_KEY_PREFIX + roomCode, 0, -1);
    }

    @Override
    public void addPlayerToRoom(String roomCode, String playerId) {
        redisService.lPush(ROOM_KEY_PREFIX + roomCode, playerId);
    }
    
    @Override
    public void updateRoomTTL(String roomCode, int ttlMinutes) {
        redisService.expire(ROOM_KEY_PREFIX + roomCode, ttlMinutes, TimeUnit.MINUTES);
    }
}
