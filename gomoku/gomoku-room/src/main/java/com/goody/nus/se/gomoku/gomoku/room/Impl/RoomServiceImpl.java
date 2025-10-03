package com.goody.nus.se.gomoku.gomoku.room.Impl;

import com.goody.nus.se.gomoku.gomoku.room.Service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.goody.nus.se.gomoku.gomoku.model.dao.room.RoomDao;

import java.util.Random;

@Service
public class RoomServiceImpl implements RoomService {
    @Autowired
    private RoomDao roomDao;

    @Override
    public String createRoom(){
        String roomCode = String.format("%06d",new Random().nextInt(1000000));

        roomDao.createRoomCode(roomCode, 3);

        return roomCode;
    }

}
