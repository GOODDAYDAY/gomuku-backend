package com.goody.nus.se.gomoku.ranking.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TODO
 *
 * @author Haotian
 * @version 1.0, 2025/9/29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeleteMeLaterRequest {
    private Long idOkay;
}
