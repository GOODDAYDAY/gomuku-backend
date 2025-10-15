package com.goody.nus.se.gomoku.gomoku.matching.service;

import com.goody.nus.se.gomoku.gomoku.api.reponse.MatchResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.MatchRequest;
import com.goody.nus.se.gomoku.gomoku.matching.MatchTestApplication;
import com.goody.nus.se.gomoku.redis.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = MatchTestApplication.class)
public class MatchServiceTest {
    @Autowired
    private MatchService matchService;

    @Autowired
    private RedisService redisService;
    @BeforeEach
    void clearRedis() {
        // warring! Clear Redis before each test
        for (String key : redisService.keys("match:*")) {
            redisService.delete(key);
        }
        for (String key : redisService.keys("room:*")) {
            redisService.delete(key);
        }
    }

    /**
     * first player waits for the second player
     */
    @Test
    void testFirstPlayerWaits() {
        MatchRequest request = new MatchRequest();
        request.setPlayerId("playerA");
        request.setMode("casual");

        MatchResponse response = matchService.match(request);

        assertThat(response.getStatus()).isEqualTo("waiting");
        assertThat(response.getRoomCode()).isNull();
        assertThat(redisService.exists("match:casual")).isTrue();
    }

    /**
     * second player matches with the first player successfully
     */
    @Test
    void testTwoPlayersMatchSuccessfully() {
        // Player A joins first
        MatchRequest requestA = new MatchRequest();
        requestA.setPlayerId("playerA");
        requestA.setMode("ranked");
        matchService.match(requestA);

        // Player B joins later
        MatchRequest requestB = new MatchRequest();
        requestB.setPlayerId("playerB");
        requestB.setMode("ranked");

        MatchResponse response = matchService.match(requestB);

        assertThat(response.getStatus()).isEqualTo("matched");
        assertThat(response.getRoomCode()).isNotNull();
        assertThat(response.getPlayers()).containsExactlyInAnyOrder("playerA", "playerB");

        // confirm the match queue is cleared
        assertThat(redisService.exists("room:" + response.getRoomCode())).isTrue();
    }

    /**
     * test multiple players match in pairs
     */
    @Test
    void testMultiplePlayersMatchInPairs() {
        for (int i = 1; i <= 4; i++) {
            MatchRequest req = new MatchRequest();
            req.setPlayerId("p" + i);
            req.setMode("casual");
            MatchResponse response = matchService.match(req);

            // odd players wait, even players match
            if (i % 2 == 0) {
                assertThat(response.getStatus()).isEqualTo("matched");
                assertThat(response.getRoomCode()).isNotNull();
            } else {
                assertThat(response.getStatus()).isEqualTo("waiting");
            }
        }
    }
}