package com.goody.nus.se.gomoku.ranking.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Leaderboard entry response
 *
 * @author chengmuqin
 * @version 1.0, 2025/10/13
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class LeaderboardEntryResponse {
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private Integer score;
    private Integer rank;

}
