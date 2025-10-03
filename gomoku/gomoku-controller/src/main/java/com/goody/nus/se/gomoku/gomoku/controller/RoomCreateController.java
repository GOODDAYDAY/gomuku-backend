package com.goody.nus.se.gomoku.gomoku.controller;

import com.goody.nus.se.gomoku.gomoku.room.Service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/lobby")
public class RoomCreateController {
    @Autowired
    private RoomService roomService;

    public RoomCreateController(RoomService roomService) {
        this.roomService = roomService;
    }
    @PostMapping("/createroom")
    public ResponseEntity<Map<String,Object>> createRoom(){
        String roomCode = roomService.createRoom();
        Map<String,Object> response = new HashMap<>();
        response.put("roomCode",roomCode);
        response.put("status","success");

        return ResponseEntity.ok(response);
    }
}
