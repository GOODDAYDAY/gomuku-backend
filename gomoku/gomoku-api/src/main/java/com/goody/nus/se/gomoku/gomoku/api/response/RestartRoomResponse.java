package com.goody.nus.se.gomoku.gomoku.api.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestartRoomResponse {
    private String status;
    private String message;
    private String roomId;
}
