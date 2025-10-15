package com.goody.nus.se.gomoku.gomoku.api.reponse;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LeaveRoomResponse {
    private String status; // "success", "notFound", "empty"
    private String message;
}
