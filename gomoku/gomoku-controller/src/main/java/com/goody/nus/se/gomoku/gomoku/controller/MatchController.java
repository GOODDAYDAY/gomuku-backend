package com.goody.nus.se.gomoku.gomoku.controller;

import com.goody.nus.se.gomoku.gomoku.api.reponse.MatchResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;
import com.goody.nus.se.gomoku.gomoku.matching.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/match")
public class MatchController {
    @Autowired
    private MatchService matchService;

    /**
     * Match the player
     * @author LiYuanXing
     */
    @PostMapping("/match")
    public MatchResponse match(@RequestBody MatchRequest request) {
        return matchService.match(request);
    }
}
