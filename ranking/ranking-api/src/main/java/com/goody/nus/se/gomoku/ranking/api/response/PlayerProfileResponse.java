package com.goody.nus.se.gomoku.ranking.api.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

/**
 * PlayerProfileResponse
 *
 * @author chengmuqin
 * @version 1.0, 2025/10/13
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlayerProfileResponse {
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private Integer level;
    private Integer exp;
    private String winRate;
    private Integer totalGames;
    private Integer nextLevelExpRequired; //Total EXP required for the next level
    private Integer expToNext; //How many upgrades are left?
    private Integer progressPercent; // Current level progress (0~100)

    // current scores for each leaderboard type
    private Map<String, Integer> scores; // e.g. {day: 12, month: 87, total: 350}
}
