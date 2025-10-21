package com.goody.nus.se.gomoku.ranking.api.request;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;

/**
 * Define the parameters required for game settlement
 *
 * @author chengmuqin
 * @version 1.0, 2025/10/13
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SettleMatchRequest {
    /** Match ID */
    @NotNull(message = "Match ID cannot be null")
    private Long matchId;

    /** Player A ID */
    @NotNull(message = "Player 1 ID cannot be null")
    private Long player1Id;

    /** Player B ID */
    @NotNull(message = "Player 2 ID cannot be null")
    private Long player2Id;

    /** Game mode type: RANKED / CASUAL / PRIVATE */
    @NotNull(message = "Mode type cannot be null")
    private String modeType;

    /** Match result: WIN / LOSE / DRAW */
    @NotNull(message = "Match result cannot be null")
    private String matchResult;

    /** Winner ID (can be null if DRAW) */
    private Long winnerId;

    /** Loser ID (can be null if DRAW) */
    private Long loserId;

}
