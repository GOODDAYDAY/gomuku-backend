package com.goody.nus.se.gomoku.ranking.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Match Record response
 *
 * @author chengmuqin
 * @version 1.0, 2025/10/13
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MatchRecordResponse {
    private Long matchId;
    private String modeType;
    private String opponentNickname;
    private String matchResult;
    private Integer scoreChange;
    private Integer expChange;
    private LocalDateTime playedAt;
}
