package com.goody.nus.se.gomoku.ranking.controller;

import com.goody.nus.se.gomoku.ranking.api.RankingService;
import com.goody.nus.se.gomoku.ranking.api.response.PlayerProfileResponse;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * test
 *
 * @author chengmuqin
 * @version 1.0, 2025/10/20
 * @since 1.0.0
 */

@RestController
@RequestMapping("/ranking")
public class RankingController {

    @Resource
    private RankingService rankingService;

    // Temporary debugging interface: Check user profile
    @GetMapping("/debug/profile/{userId}")
    public PlayerProfileResponse debugProfile(@PathVariable Long userId) {
        return rankingService.getPlayerProfile(userId);
    }
}
