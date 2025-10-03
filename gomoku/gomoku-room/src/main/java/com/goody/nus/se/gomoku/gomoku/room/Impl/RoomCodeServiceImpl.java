package com.goody.nus.se.gomoku.gomoku.room.Impl;

import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.goody.nus.se.gomoku.gomoku.model.dao.room.RoomCodeDao;

import java.util.Random;

@Service
public class RoomCodeServiceImpl implements RoomCodeService {
    @Autowired
    private RoomCodeDao roomCodeDao;

    @Override
    public String createRoom(){
        String roomCode = String.format("%06d",new Random().nextInt(1000000));

        roomCodeDao.createRoomCode(roomCode, 3);

        return roomCode;
    }

}
