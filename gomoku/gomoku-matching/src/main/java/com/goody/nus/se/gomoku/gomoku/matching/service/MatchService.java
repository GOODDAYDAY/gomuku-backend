package com.goody.nus.se.gomoku.gomoku.matching.service;

import com.goody.nus.se.gomoku.gomoku.api.reponse.MatchResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;

public interface MatchService {
    MatchResponse match(MatchRequest request);
}
