package com.goody.nus.se.gomoku.gomoku.room.Impl;

import com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum;
import com.goody.nus.se.gomoku.common.exception.BizException;
import com.goody.nus.se.gomoku.gomoku.api.reponse.JoinRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.CreateRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.JoinRoomRequest;
import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.goody.nus.se.gomoku.gomoku.room.RoomCodeDao;

import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class RoomCodeServiceImpl implements RoomCodeService {
    @Autowired
    private RoomCodeDao roomCodeDao;

    /**
     * create room code service
     * In checking
     * @author LiYuanXing
     */
    @Override
    public String createRoom(CreateRoomRequest request) {
        int maxTry = 10, ttlMinutes = 3, bound = 1000000;
        String roomCode = String.format("%06d",new Random().nextInt(bound));
        for(int trying = 0; trying < maxTry; trying++) {
            if (!roomCodeDao.exists(roomCode)) {
                roomCodeDao.createRoomCode(roomCode, ttlMinutes);
                return roomCode;
            }
        }
        throw new BizException(ErrorCodeEnum.RETRY, "create room code");
    }

    /**
     * join room service
     * @author LiYuanXing
     */
    @Override
    public JoinRoomResponse joinRoom(JoinRoomRequest request) {
        if (!roomCodeDao.exists(request.getRoomCode())) {
            return new JoinRoomResponse("Not Found", null);
        }
        List<String> players = roomCodeDao.getPlayersByRoom(request.getRoomCode());

        if(players == null || players.isEmpty()) {
            roomCodeDao.addPlayerToRoom(request.getRoomCode(),request.getPlayerId());
            roomCodeDao.updateRoomTTL(request.getRoomCode(), 3);
            return new JoinRoomResponse("waiting", null);
        }

        if (players.size() == 1) {
            roomCodeDao.addPlayerToRoom(request.getRoomCode(),request.getPlayerId());
            List<String> updatedPlayers = roomCodeDao.getPlayersByRoom(request.getRoomCode());
            roomCodeDao.updateRoomTTL(request.getRoomCode(), 20);
            return new JoinRoomResponse("matched", updatedPlayers);
        }

        // room is full
        return new JoinRoomResponse("full", players);
    }
}
