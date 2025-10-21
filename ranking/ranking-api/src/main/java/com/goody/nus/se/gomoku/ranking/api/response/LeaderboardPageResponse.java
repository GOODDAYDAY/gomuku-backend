package com.goody.nus.se.gomoku.ranking.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The entire list interface is returned as a whole at one time
 *
 * @author chengmuqin
 * @version 1.0, 2025/10/20
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaderboardPageResponse {
    // 排名前 N（通常是 50）
    private List<LeaderboardEntryResponse> topList;

    // 当前用户自己的排名数据（可为 null 表示不展示 me）
    private LeaderboardEntryResponse me;

    // 总玩家数量（用于显示 “/ 1000 Players”）
    private Integer totalPlayers;

    // DAILY / MONTHLY / SEASONAL / TOTAL
    private String scope;

}
