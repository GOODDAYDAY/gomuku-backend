package com.goody.nus.se.gomoku.gomoku.room.Impl;

import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.goody.nus.se.gomoku.gomoku.model.dao.room.RoomCodeDao;

import java.util.Random;

/**
 * create room code service
 *
 * @author LiYuanXing
 */
@Service
public class RoomCodeServiceImpl implements RoomCodeService {
    @Autowired
    private RoomCodeDao roomCodeDao;

    @Override
    public String createRoom(){
        int maxTry = 10, ttlMinutes = 3, bound = 1000000;
        String roomCode = String.format("%06d",new Random().nextInt(bound));
        for(int trying = 0; trying < maxTry; trying++){
            if (!roomCodeDao.exists(roomCode)){
                roomCodeDao.createRoomCode(roomCode, ttlMinutes);
                return roomCode;
            }
        }
        throw new RuntimeException("Failed to generate unique room code after " + maxTry + " attempts");
    }
}
