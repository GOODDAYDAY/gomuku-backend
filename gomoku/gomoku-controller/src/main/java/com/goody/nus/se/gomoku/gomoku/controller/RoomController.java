package com.goody.nus.se.gomoku.gomoku.controller;

import com.goody.nus.se.gomoku.gomoku.api.reponse.CreateRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.reponse.JoinRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.reponse.LeaveRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.CreateRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.JoinRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.LeaveRoomRequest;
import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lobby")
public class RoomController {
    @Autowired
    private RoomCodeService roomCodeService;

    /**
     * Create the room code
     * @author LiYuanXing
     */
    @PostMapping("/create-room")
    public ApiResult<CreateRoomResponse> createRoom(@RequestHeader("playerId") String playerId) {
        String roomCode = roomCodeService.createRoom();
        CreateRoomResponse response = new CreateRoomResponse(roomCode);
        return ApiResult.success(response);
    }

    /**
     * Join the room with room code
     * @author LiYuanXing
     */
    @PostMapping("/join-room")
    public ApiResult<JoinRoomResponse> joinRoom(@RequestBody JoinRoomRequest request,
                                                @RequestHeader("playerId") String playerId) {
        JoinRoomResponse response = roomCodeService.joinRoom(request, playerId);
        return ApiResult.success(response);
    }

    /**
     * Leave the room
     * @author LiYuanXing
     */
    @PostMapping("/leave")
    public ApiResult<LeaveRoomResponse> leaveRoom(@RequestBody LeaveRoomRequest request) {
        LeaveRoomResponse response = roomCodeService.leaveRoom(request);
        return ApiResult.success(response);
    }
}
