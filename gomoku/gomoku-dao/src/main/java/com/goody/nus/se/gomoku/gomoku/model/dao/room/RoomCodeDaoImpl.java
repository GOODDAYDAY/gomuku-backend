package com.goody.nus.se.gomoku.gomoku.model.dao.room;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.TimeUnit;


@Repository
public class RoomCodeDaoImpl implements RoomCodeDao {
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Override
    public void createRoomCode(String roomCode, int ttlMinutes) {
        redisTemplate.opsForValue().set("room:" + roomCode, "active", ttlMinutes, TimeUnit.MINUTES);
    }

    @Override
    public boolean exists(String roomCode) {
        return Boolean.TRUE.equals(redisTemplate.hasKey("room:" + roomCode));
    }

    @Override
    public List<String> getPlayersByRoom(String roomCode) {
        return redisTemplate.opsForList().range("room:" + roomCode, 0, -1);
    }

    @Override
    public void addPlayerToRoom(String roomCode, String playerId) {
        redisTemplate.opsForList().rightPush("room:" + roomCode, playerId);
    }
}
