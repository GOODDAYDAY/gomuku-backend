package com.goody.nus.se.gomoku.gomoku.api.reponse;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MatchResponse {
    private String status;
    private String message;
    private String roomCode;
}
