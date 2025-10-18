package com.goody.nus.se.gomoku.gomoku.api.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * The response of join room
 * @version v.1
 * @author Li YuanXing
 */
@Data
@AllArgsConstructor
public class JoinRoomResponse {
    private String status; //waiting;matched;full;not found;
    private List<String> players;
}
