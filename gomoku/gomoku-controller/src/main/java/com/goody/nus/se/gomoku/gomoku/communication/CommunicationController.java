package com.goody.nus.se.gomoku.gomoku.communication;

import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Communication REST endpoints
 *
 * Provides lightweight helper APIs related to realtime communication,
 * such as online connection counters.
 */
@RestController
@RequestMapping("/communication")
@RequiredArgsConstructor
public class CommunicationController {

    private final CommunicationRoomRegistry roomRegistry;

    /**
     * Get total number of active WebSocket connections across all rooms.
     *
     * This is used by the frontend to display a live online users count.
     *
     * @return ApiResult with integer count
     */
    @GetMapping("/online-count")
    public ApiResult<Integer> getOnlineCount() {
        int count = roomRegistry.getTotalConnections();
        return ApiResult.success(count);
    }
}

