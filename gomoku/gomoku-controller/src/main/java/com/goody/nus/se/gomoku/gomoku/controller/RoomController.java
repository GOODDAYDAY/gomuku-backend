package com.goody.nus.se.gomoku.gomoku.controller;

import com.goody.nus.se.gomoku.gomoku.api.request.JoinRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.LeaveRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.RestartRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.CreateRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.response.JoinRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.response.LeaveRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.response.RestartRoomResponse;
import com.goody.nus.se.gomoku.gomoku.room.Service.RoomCodeService;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/lobby")
public class RoomController {
    @Autowired
    private RoomCodeService roomCodeService;

    /**
     * Create the room code
     *
     * @author LiYuanXing
     */
    @PostMapping("/create-room")
    public ApiResult<CreateRoomResponse> createRoom(@RequestHeader("X-User-Id") String playerId) {
        String roomCode = roomCodeService.createRoom();
        CreateRoomResponse response = new CreateRoomResponse(roomCode);
        return ApiResult.success(response);
    }

    /**
     * Join the room with room code
     *
     * @author LiYuanXing
     */
    @PostMapping("/join-room")
    public ApiResult<JoinRoomResponse> joinRoom(@RequestBody JoinRoomRequest request,
                                                @RequestHeader("X-User-Id") String playerId) {
        JoinRoomResponse response = roomCodeService.joinRoom(request, playerId);
        return ApiResult.success(response);
    }

    /**
     * Leave the room
     *
     * @author LiYuanXing
     */
    @PostMapping("/leave")
    public ApiResult<LeaveRoomResponse> leaveRoom(@RequestBody LeaveRoomRequest request, @RequestHeader("X-User-Id") String playerId) {
        LeaveRoomResponse response = roomCodeService.leaveRoom(request, playerId);
        return ApiResult.success(response);
    }

    /**
     * Restart the room
     *
     * @author LiYuanXing
     */
    @PostMapping("/restart")
    public RestartRoomResponse restartRoom(@RequestBody RestartRoomRequest request, @RequestHeader("X-User-Id") String playerId) {
        return roomCodeService.restartRoom(request, playerId);
    }
}
