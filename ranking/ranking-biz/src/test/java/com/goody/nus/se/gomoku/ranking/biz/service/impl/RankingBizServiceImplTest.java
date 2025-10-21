package com.goody.nus.se.gomoku.ranking.biz.service.impl;

import com.goody.nus.se.gomoku.ranking.TestDbApplication;
import com.goody.nus.se.gomoku.ranking.api.request.SettleMatchRequest;
import com.goody.nus.se.gomoku.ranking.api.response.LeaderboardPageResponse;
import com.goody.nus.se.gomoku.ranking.api.response.PlayerProfileResponse;
import com.goody.nus.se.gomoku.ranking.biz.RankingService;
import com.goody.nus.se.gomoku.ranking.model.dto.*;
import com.goody.nus.se.gomoku.ranking.service.interfaces.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for {@link RankingBizServiceImpl}
 * Uses @SpringBootTest to load full Spring context including AOP
 *
 * @author chengmuqin
 * @version 1.1, 2025/10/21
 */
@SpringBootTest(classes = TestDbApplication.class)
class RankingBizServiceImplTest {

    @Autowired
    private RankingService rankingBizService;

    @Autowired
    private IRankingService rankingService;

    @Autowired
    private IScoreService scoreService;

    @Autowired
    private ILeaderboardRuleService leaderboardRuleService;

    @Autowired
    private ILevelRuleService levelRuleService;

    @Autowired
    private IScoreRuleService scoreRuleService;

    @Autowired
    private ILevelService levelService;

    private Long testUserId;
    private Long testMatchId;
    private static boolean configDataInitialized = false;

    @BeforeEach
    void setUp() {
        // Use unique IDs for each test to avoid conflicts
        long timestamp = System.currentTimeMillis();
        testUserId = timestamp;
        testMatchId = timestamp;

        // Initialize config data once for all tests
        if (!configDataInitialized) {
            initializeConfigData();
            configDataInitialized = true;
        }
    }

    /**
     * Initialize configuration data needed for ranking system to work
     * This includes leaderboard rules, level rules, score rules, and level definitions
     */
    private void initializeConfigData() {
        LocalDateTime now = LocalDateTime.now();

        // 1. Create Level definitions (Level 0, 1, 2, 3...)
        if (levelService.findAll().isEmpty()) {
            levelService.save(LevelDTO.builder()
                    .id(1L)
                    .expRequired(0)
                    .createdTime(now)
                    .updatedTime(now)
                    .build());
            levelService.save(LevelDTO.builder()
                    .id(2L)
                    .expRequired(100)
                    .createdTime(now)
                    .updatedTime(now)
                    .build());
            levelService.save(LevelDTO.builder()
                    .id(3L)
                    .expRequired(300)
                    .createdTime(now)
                    .updatedTime(now)
                    .build());
        }

        // 2. Create LeaderboardRule (TOTAL, DAILY, MONTHLY, SEASONAL)
        if (leaderboardRuleService.findAll().isEmpty()) {
            int currentTime = (int) (System.currentTimeMillis() / 1000);
            int farFuture = currentTime + 365 * 24 * 3600; // 1 year from now

            leaderboardRuleService.save(LeaderboardRuleDTO.builder()
                    .type("TOTAL")
                    .startTime(0)
                    .endTime(farFuture)
                    .description("Total leaderboard")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            leaderboardRuleService.save(LeaderboardRuleDTO.builder()
                    .type("DAILY")
                    .startTime(currentTime - 3600)
                    .endTime(farFuture)
                    .description("Daily leaderboard")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            leaderboardRuleService.save(LeaderboardRuleDTO.builder()
                    .type("MONTHLY")
                    .startTime(currentTime - 3600)
                    .endTime(farFuture)
                    .description("Monthly leaderboard")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            leaderboardRuleService.save(LeaderboardRuleDTO.builder()
                    .type("SEASONAL")
                    .startTime(currentTime - 3600)
                    .endTime(farFuture)
                    .description("Seasonal leaderboard")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());
        }

        // 3. Create LevelRule (exp rewards for different modes and results)
        if (levelRuleService.findAll().isEmpty()) {
            // RANKED mode
            levelRuleService.save(LevelRuleDTO.builder()
                    .modeType("RANKED")
                    .matchResult("WIN")
                    .expValue(50)
                    .description("Ranked win exp")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            levelRuleService.save(LevelRuleDTO.builder()
                    .modeType("RANKED")
                    .matchResult("LOSE")
                    .expValue(10)
                    .description("Ranked lose exp")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            levelRuleService.save(LevelRuleDTO.builder()
                    .modeType("RANKED")
                    .matchResult("DRAW")
                    .expValue(20)
                    .description("Ranked draw exp")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            // CASUAL mode
            levelRuleService.save(LevelRuleDTO.builder()
                    .modeType("CASUAL")
                    .matchResult("WIN")
                    .expValue(30)
                    .description("Casual win exp")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            levelRuleService.save(LevelRuleDTO.builder()
                    .modeType("CASUAL")
                    .matchResult("LOSE")
                    .expValue(5)
                    .description("Casual lose exp")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            levelRuleService.save(LevelRuleDTO.builder()
                    .modeType("CASUAL")
                    .matchResult("DRAW")
                    .expValue(10)
                    .description("Casual draw exp")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());
        }

        // 4. Create ScoreRule (score changes for ranked matches)
        if (scoreRuleService.findAll().isEmpty()) {
            scoreRuleService.save(ScoreRuleDTO.builder()
                    .modeType("RANKED")
                    .matchResult("WIN")
                    .scoreValue(25)
                    .description("Ranked win score")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            scoreRuleService.save(ScoreRuleDTO.builder()
                    .modeType("RANKED")
                    .matchResult("LOSE")
                    .scoreValue(-15)
                    .description("Ranked lose score")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());

            scoreRuleService.save(ScoreRuleDTO.builder()
                    .modeType("RANKED")
                    .matchResult("DRAW")
                    .scoreValue(0)
                    .description("Ranked draw score")
                    .createdTime(now)
                    .updatedTime(now)
                    .build());
        }
    }

    @AfterEach
    void tearDown() {
        // Clean up test data
        try {
            // Find and delete all rankings for test user
            RankingDTO ranking = rankingService.findAll().stream()
                    .filter(r -> r.getUserId().equals(testUserId))
                    .findFirst()
                    .orElse(null);
            if (ranking != null) {
                rankingService.deleteById(ranking.getId());
            }

            // Find and delete all scores for test user
            scoreService.findAll().stream()
                    .filter(s -> s.getUserId().equals(testUserId))
                    .forEach(s -> scoreService.deleteById(s.getId()));
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }

    // ==================== Context Tests ====================

    @Test
    void contextLoads() {
        assertNotNull(rankingBizService);
        assertNotNull(rankingService);
        assertNotNull(scoreService);
    }

    // ==================== Get Player Profile Tests ====================

    @Test
    void getPlayerProfile_withNewUser_shouldCreateDefaultProfile() {
        // When - get profile for a new user who has no ranking record
        PlayerProfileResponse profile = rankingBizService.getPlayerProfile(testUserId);

        // Then - should return default profile with level 0 and 0 exp
        assertNotNull(profile);
        assertEquals(testUserId, profile.getUserId());
        assertEquals(0, profile.getLevel());
        assertEquals(0, profile.getExp());
        assertEquals("0%", profile.getWinRate());
        assertEquals(0, profile.getTotalGames());
        assertNotNull(profile.getScores());
        assertEquals(0, profile.getScores().get("total"));

        // Verify progress fields
        assertNotNull(profile.getProgressPercent());
        assertNotNull(profile.getExpToNext());
    }

    @Test
    void getPlayerProfile_afterSettleMatch_shouldReflectUpdatedStats() {
        // Given - settle a match for the test user (as winner)
        SettleMatchRequest request = SettleMatchRequest.builder()
                .matchId(testMatchId)
                .player1Id(testUserId)
                .player2Id(testUserId + 1)
                .modeType("RANKED")
                .matchResult("WIN")
                .winnerId(testUserId)
                .loserId(testUserId + 1)
                .build();

        // When - settle the match
        rankingBizService.settleMatch(request);

        // Then - get profile and verify stats are updated
        PlayerProfileResponse profile = rankingBizService.getPlayerProfile(testUserId);
        assertNotNull(profile);
        assertEquals(testUserId, profile.getUserId());

        // Verify exp is increased (exact value depends on level_rule configuration)
        assertTrue(profile.getExp() > 0, "Exp should be greater than 0 after winning");

        // Verify total games is 1
        assertEquals(1, profile.getTotalGames());

        // Verify win rate is 100%
        assertEquals("100.0%", profile.getWinRate());

        // Verify score is updated (should be positive for RANKED win)
        assertNotNull(profile.getScores());
        int totalScore = profile.getScores().get("total");
        assertTrue(totalScore > 0, "Score should be positive after winning a ranked match");
    }

    // ==================== Settle Match Tests ====================

    @Test
    void settleMatch_withValidRequest_shouldCreateRankingAndScoreRecords() {
        // Given
        SettleMatchRequest request = SettleMatchRequest.builder()
                .matchId(testMatchId)
                .player1Id(testUserId)
                .player2Id(testUserId + 1)
                .modeType("RANKED")
                .matchResult("WIN")
                .winnerId(testUserId)
                .loserId(testUserId + 1)
                .build();

        // When
        rankingBizService.settleMatch(request);

        // Then - verify ranking record is created
        RankingDTO ranking = rankingService.findAll().stream()
                .filter(r -> r.getUserId().equals(testUserId))
                .findFirst()
                .orElse(null);
        assertNotNull(ranking, "Ranking record should be created");
        assertTrue(ranking.getTotalExp() > 0, "Total exp should be greater than 0");
        assertTrue(ranking.getCurrentTotalScore() > 0, "Total score should be greater than 0 for ranked match");

        // Then - verify score record is created
        boolean scoreExists = scoreService.findAll().stream()
                .anyMatch(s -> s.getUserId().equals(testUserId) && s.getMatchId().equals(testMatchId));
        assertTrue(scoreExists, "Score record should be created for the match");
    }

    @Test
    void settleMatch_withCasualMode_shouldNotChangeScore() {
        // Given - casual mode match
        SettleMatchRequest request = SettleMatchRequest.builder()
                .matchId(testMatchId)
                .player1Id(testUserId)
                .player2Id(testUserId + 1)
                .modeType("CASUAL")
                .matchResult("WIN")
                .winnerId(testUserId)
                .loserId(testUserId + 1)
                .build();

        // When
        rankingBizService.settleMatch(request);

        // Then - verify exp is gained but score remains 0
        PlayerProfileResponse profile = rankingBizService.getPlayerProfile(testUserId);
        assertTrue(profile.getExp() > 0, "Exp should be gained even in casual mode");
        assertEquals(0, profile.getScores().get("total"), "Score should remain 0 in casual mode");
    }

    // ==================== Get Leaderboard Tests ====================

    @Test
    void getLeaderboard_withValidScope_shouldReturnLeaderboardData() {
        // Given - create some ranking data first
        SettleMatchRequest request = SettleMatchRequest.builder()
                .matchId(testMatchId)
                .player1Id(testUserId)
                .player2Id(testUserId + 1)
                .modeType("RANKED")
                .matchResult("WIN")
                .winnerId(testUserId)
                .loserId(testUserId + 1)
                .build();
        rankingBizService.settleMatch(request);

        // When - get daily leaderboard
        LeaderboardPageResponse response = rankingBizService.getLeaderboard("DAILY", 1, 50, testUserId);

        // Then - should return leaderboard with data
        assertNotNull(response);
        assertNotNull(response.getTopList());
        assertTrue(response.getTotalPlayers() >= 0);

        // If user has ranking data, should include in leaderboard
        if (response.getMe() != null) {
            assertEquals(testUserId, response.getMe().getUserId());
            assertNotNull(response.getMe().getRank());
        }
    }

    // ==================== Integration Flow Tests ====================

    @Test
    void completeRankingFlow_settleMatchAndGetProfile() {
        // 1. Settle first match (win)
        SettleMatchRequest match1 = SettleMatchRequest.builder()
                .matchId(testMatchId)
                .player1Id(testUserId)
                .player2Id(testUserId + 1)
                .modeType("RANKED")
                .matchResult("WIN")
                .winnerId(testUserId)
                .loserId(testUserId + 1)
                .build();
        rankingBizService.settleMatch(match1);

        // 2. Get profile after first match
        PlayerProfileResponse profile1 = rankingBizService.getPlayerProfile(testUserId);
        assertNotNull(profile1);
        assertEquals(1, profile1.getTotalGames());
        assertEquals("100.0%", profile1.getWinRate());
        int expAfterFirstMatch = profile1.getExp();
        int scoreAfterFirstMatch = profile1.getScores().get("total");

        // 3. Settle second match (lose)
        SettleMatchRequest match2 = SettleMatchRequest.builder()
                .matchId(testMatchId + 1)
                .player1Id(testUserId)
                .player2Id(testUserId + 1)
                .modeType("RANKED")
                .matchResult("LOSE")
                .winnerId(testUserId + 1)
                .loserId(testUserId)
                .build();
        rankingBizService.settleMatch(match2);

        // 4. Get profile after second match
        PlayerProfileResponse profile2 = rankingBizService.getPlayerProfile(testUserId);
        assertNotNull(profile2);
        assertEquals(2, profile2.getTotalGames());
        assertEquals("50.0%", profile2.getWinRate());

        // Exp should still increase (even on loss)
        assertTrue(profile2.getExp() > expAfterFirstMatch, "Exp should increase even after losing");

        // Score might decrease or stay same depending on score_rule
        // Just verify it's different from first match
        assertNotEquals(scoreAfterFirstMatch, profile2.getScores().get("total"));
    }
}
