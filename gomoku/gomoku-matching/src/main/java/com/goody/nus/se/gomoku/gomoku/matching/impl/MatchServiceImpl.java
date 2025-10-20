package com.goody.nus.se.gomoku.gomoku.matching.impl;

import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.MatchResponse;
import com.goody.nus.se.gomoku.gomoku.matching.service.IMatchService;
import com.goody.nus.se.gomoku.gomoku.room.RoomCodeDao;
import com.goody.nus.se.gomoku.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class MatchServiceImpl implements IMatchService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private RoomCodeDao roomCodeDao;

    private static final String CASUAL_QUEUE = "match:casual";
    private static final String RANKED_QUEUE = "match:ranked";
    private static final int ROOM_TTL_MINUTES = 3;

    @Override
    public MatchResponse match(MatchRequest request, String playerId) {
        String mode = request.getMode();

        String queueKey = "casual".equalsIgnoreCase(mode) ? CASUAL_QUEUE : RANKED_QUEUE;

        MatchResponse response = new MatchResponse();

        // Check if player is already in the queue (deduplication for idempotency)
        var currentQueue = redisService.lRange(queueKey, 0, -1);
        if (currentQueue != null && currentQueue.contains(playerId)) {
            log.info("[Match] Player {} already in {} queue, skipping duplicate request", playerId, mode);
            response.setStatus("waiting");
            response.setMessage("You are already in the " + mode + " queue, waiting for another player...");
            return response;
        }

        // Join the queue
        redisService.lPush(queueKey, playerId);

        int queueSize = redisService.lSize(queueKey);
        log.info("[Match] Player {} joined {} queue (size = {})", playerId, mode, queueSize);

        // If there are at least two players, match them
        if (queueSize % 2 == 0) {
            // get the last two players
            var players = redisService.lRange(queueKey, queueSize - 2, queueSize - 1);
            String playerA = (String) players.get(0);
            String playerB = (String) players.get(1);

            // create a room for the two players
            String roomCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            roomCodeDao.createRoomCode(roomCode, ROOM_TTL_MINUTES);
            roomCodeDao.addPlayerToRoom(roomCode, playerA);
            roomCodeDao.addPlayerToRoom(roomCode, playerB);

            // remove the matched players from the queue
            redisService.getList(queueKey).remove(playerA);
            redisService.getList(queueKey).remove(playerB);

            response.setStatus("matched");
            response.setRoomCode(roomCode);
            response.setPlayers(Arrays.asList(playerA, playerB));
            response.setMessage("Matched with another player! Room created: " + roomCode);

            log.info("[Match]  Players {} & {} matched into room {}", playerA, playerB, roomCode);
        } else {
            response.setStatus("waiting");
            response.setMessage("Waiting for another player to join " + mode + " queue...");
        }

        // set expiration for the queue key to avoid stale data
        redisService.expire(queueKey, 3, TimeUnit.MINUTES);

        return response;
    }

    @Override
    public String findPlayerQueue(String playerId) {
        // Check casual queue
        var casualQueue = redisService.lRange(CASUAL_QUEUE, 0, -1);
        if (casualQueue != null && casualQueue.contains(playerId)) {
            return "casual";
        }

        // Check ranked queue
        var rankedQueue = redisService.lRange(RANKED_QUEUE, 0, -1);
        if (rankedQueue != null && rankedQueue.contains(playerId)) {
            return "ranked";
        }

        return null;
    }
}
