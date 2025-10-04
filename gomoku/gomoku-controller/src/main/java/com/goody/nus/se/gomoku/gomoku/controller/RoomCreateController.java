package com.goody.nus.se.gomoku.gomoku.controller;

import com.goody.nus.se.gomoku.gomoku.api.reponse.CreateRoomResponse;
import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/lobby")
public class RoomCreateController {
    @Autowired
    private RoomCodeService roomCodeService;

    /**
     * Create the room code
     * @author LiYuanXing
     */
    @PostMapping("/create-room")
    public ApiResult<CreateRoomResponse> createRoom(){
        String roomCode = roomCodeService.createRoom();
        CreateRoomResponse response = new CreateRoomResponse(roomCode);
        return ApiResult.success(response);
    }
}
