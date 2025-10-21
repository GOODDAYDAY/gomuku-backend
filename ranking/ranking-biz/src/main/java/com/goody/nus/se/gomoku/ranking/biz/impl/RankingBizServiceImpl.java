package com.goody.nus.se.gomoku.ranking.biz.impl;

import com.goody.nus.se.gomoku.ranking.biz.RankingService;
import com.goody.nus.se.gomoku.ranking.api.request.SettleMatchRequest;
import com.goody.nus.se.gomoku.ranking.api.response.LeaderboardEntryResponse;
import com.goody.nus.se.gomoku.ranking.api.response.LeaderboardPageResponse;
import com.goody.nus.se.gomoku.ranking.api.response.MatchRecordResponse;
import com.goody.nus.se.gomoku.ranking.api.response.PlayerProfileResponse;
import com.goody.nus.se.gomoku.ranking.model.dao.*;
import com.goody.nus.se.gomoku.ranking.model.entity.*;
import com.goody.nus.se.gomoku.ranking.model.entity.LeaderboardRule;
import com.goody.nus.se.gomoku.ranking.model.entity.Ranking;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;


import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


import static org.mybatis.dynamic.sql.SqlBuilder.*;

@Service
public class RankingBizServiceImpl implements RankingService {

    @Resource private LeaderboardRuleMapper leaderboardRuleMapper;
    @Resource private RankingMapper rankingMapper;
    @Resource private ScoreMapper scoreMapper;
    @Resource private ScoreRuleMapper scoreRuleMapper;
    @Resource private LevelRuleMapper levelRuleMapper;
    @Resource private LevelMapper levelMapper;

    /**
     * 结算一场比赛（对双方都结算）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleMatch(SettleMatchRequest req) {
        boolean isRanked = "RANKED".equalsIgnoreCase(req.getModeType());

        // 1️⃣ 获取当前有效的排行榜配置（daily/monthly/seasonal/total）
        int now = (int) (System.currentTimeMillis() / 1000);
        List<LeaderboardRule> activeRules = leaderboardRuleMapper.select(c ->
                c.where(LeaderboardRuleDynamicSqlSupport.startTime, isLessThanOrEqualTo(now))
                        .and(LeaderboardRuleDynamicSqlSupport.endTime, isGreaterThanOrEqualTo(now))
        );
        if (activeRules.isEmpty()) {
            throw new RuntimeException("No active leaderboard_rule found for now");
        }
        Map<String, LeaderboardRule> ruleByType = activeRules.stream()
                .collect(Collectors.toMap(LeaderboardRule::getType, it -> it, (a, b) -> a));

        // 2️⃣ 对 A 和 B 都结算（winner / loser 各一次）
        settleForOnePlayer(req, req.getPlayer1Id(), whoResult(req, req.getPlayer1Id()), isRanked, ruleByType);
        settleForOnePlayer(req, req.getPlayer2Id(), whoResult(req, req.getPlayer2Id()), isRanked, ruleByType);
    }

    private Level findCurrentLevel(List<Level> levels, int exp) {
        // 默认 Level 0
        Level current = new Level();
        current.setId(0L);
        current.setExpRequired(0);

        for (Level lv : levels) {
            if (lv.getExpRequired() != null && lv.getExpRequired() <= exp
                    && lv.getExpRequired() > current.getExpRequired()) {
                current = lv;
            }
        }
        return current;
    }

    private Level findNextLevel(List<Level> levels, Level current) {
        return levels.stream()
                .filter(lv -> lv.getExpRequired() != null && lv.getExpRequired() > current.getExpRequired())
                .min(Comparator.comparing(Level::getExpRequired))
                .orElse(null);
    }

    private Integer calcProgress(int exp, Level current, Level next) {
        if (next == null) return 100;
        int currBase = current.getExpRequired();
        int range = next.getExpRequired() - currBase;
        return (int) (((exp - currBase) * 100.0) / range);
    }


    @Override
    public PlayerProfileResponse getPlayerProfile(Long userId) {

        // 1) 读取 TOTAL leaderboard_rule
        LeaderboardRule totalRule = leaderboardRuleMapper.select(c ->
                c.where(LeaderboardRuleDynamicSqlSupport.type, isEqualTo("TOTAL"))
        ).stream().findFirst().orElseThrow(() ->
                new RuntimeException("TOTAL leaderboard_rule not found")
        );

        // 2) 查 TOTAL 对应的 ranking 记录，如果没有则创建一个
        Ranking ranking = rankingMapper.selectOne(c ->
                c.where(RankingDynamicSqlSupport.userId, isEqualTo(userId))
                        .and(RankingDynamicSqlSupport.leaderboardRuleId, isEqualTo(totalRule.getId()))
        ).orElseGet(() -> {
            Ranking r = new Ranking();
            r.setUserId(userId);
            r.setLeaderboardRuleId(totalRule.getId());
            r.setTotalExp(0);
            r.setLevelId(0L); // 从 Level 0 起
            r.setCurrentTotalScore(0);
            r.setCreatedTime(LocalDateTime.now());
            r.setUpdatedTime(LocalDateTime.now());
            rankingMapper.insertSelective(r);
            return r;
        });

        int totalExp = Optional.ofNullable(ranking.getTotalExp()).orElse(0);
        int currentScore = Optional.ofNullable(ranking.getCurrentTotalScore()).orElse(0);

        // 3) 查 score 表统计 TOTAL 局数 /胜率
        List<Score> scoreList = scoreMapper.select(c ->
                c.where(ScoreDynamicSqlSupport.userId, isEqualTo(userId))
                        .and(ScoreDynamicSqlSupport.leaderboardRuleId, isEqualTo(totalRule.getId()))
        );

        int totalGames = scoreList.size();
        long wins = scoreList.stream()
                .filter(s -> "WIN".equalsIgnoreCase(s.getMatchResult()))
                .count();

        String winRate = totalGames == 0 ?
                "0%" :
                String.format("%.1f%%", wins * 100.0 / totalGames);

        // 4) 计算等级 & 进度条
        List<Level> levels = levelMapper.select(c -> c);
        Level currentLevel = findCurrentLevel(levels, totalExp);
        Level nextLevel = findNextLevel(levels, currentLevel);

        Integer nextLevelExpRequired = nextLevel == null ? null : nextLevel.getExpRequired();
        Integer expToNext = nextLevel == null ? 0 : nextLevel.getExpRequired() - totalExp;
        Integer progressPercent = calcProgress(totalExp, currentLevel, nextLevel);

        // 5) 只展示 TOTAL Score
        Map<String, Integer> scoresMap = Map.of("total", currentScore);

        return PlayerProfileResponse.builder()
                .userId(userId)
                .nickname(null)        // TODO: 等 user 服务提供 HTTP 接口后填充
                .avatarUrl(null)       // TODO: 从 user 服务查
                .level(currentLevel.getId().intValue())
                .exp(totalExp)
                .winRate(winRate)
                .totalGames(totalGames)
                .nextLevelExpRequired(nextLevelExpRequired)
                .expToNext(expToNext)
                .progressPercent(progressPercent)
                .scores(scoresMap)
                .build();
    }


    @Override
    public List<LeaderboardEntryResponse> getLeaderboard(String scope, int page, int size) {
        return List.of();
    }

    @Override
    public LeaderboardPageResponse getLeaderboard(String scope, int page, int size, Long userId) {
        // 0) 规格化 scope（只支持：DAILY / MONTHLY / SEASONAL）
        String normalized = (scope == null ? "TOTAL" : scope.trim()).toUpperCase();
        if (!normalized.equals("DAILY") && !normalized.equals("MONTHLY") && !normalized.equals("SEASONAL")) {
            // TOTAL 或非法 scope：按照约定，返回空榜
            return LeaderboardPageResponse.builder()
                    // 如果 LeaderboardPageResponse 没有 scope 字段，删除这一行即可
                    .scope(normalized)
                    .topList(Collections.emptyList())
                    .me(null)
                    .totalPlayers(0)
                    .build();
        }

        // 1) 查找该 scope 对应的有效 leaderboard_rule
        int now = (int) (System.currentTimeMillis() / 1000);
        final String finalScope = normalized; // for lambda
        Optional<LeaderboardRule> optRule = leaderboardRuleMapper.selectOne(c ->
                c.where(LeaderboardRuleDynamicSqlSupport.type, isEqualTo(finalScope))
                        .and(LeaderboardRuleDynamicSqlSupport.startTime, isLessThanOrEqualTo(now))
                        .and(LeaderboardRuleDynamicSqlSupport.endTime, isGreaterThanOrEqualTo(now))
        );
        if (optRule.isEmpty()) {
            throw new RuntimeException("No active leaderboard_rule for scope=" + normalized);
        }
        Long ruleId = optRule.get().getId();

        // 2) 查询 Top50（忽略 page/size）
        List<Ranking> topRankings = rankingMapper.select(c ->
                c.where(RankingDynamicSqlSupport.leaderboardRuleId, isEqualTo(ruleId))
                        .orderBy(
                                RankingDynamicSqlSupport.currentTotalScore.descending(), // 主排序：分数高在前
                                RankingDynamicSqlSupport.updatedTime,                    // tie-break1：谁先达到
                                RankingDynamicSqlSupport.userId                          // tie-break2：稳定顺序
                        )
                        .limit(50)
        );

        List<LeaderboardEntryResponse> topList = new ArrayList<>(topRankings.size());
        int rankCounter = 1;
        for (Ranking r : topRankings) {
            topList.add(LeaderboardEntryResponse.builder()
                    .userId(r.getUserId())
                    .nickname(null) // 等对接 user-service 再填
                    .avatarUrl(null)
                    .score(Optional.ofNullable(r.getCurrentTotalScore()).orElse(0))
                    .rank(rankCounter++)
                    .build());
        }

        // 3) me 区块：如果传了 userId 就返回该用户的实时排名（可能在 Top50 外）
        LeaderboardEntryResponse me = null;
        if (userId != null) {
            Optional<Ranking> meRowOpt = rankingMapper.selectOne(c ->
                    c.where(RankingDynamicSqlSupport.leaderboardRuleId, isEqualTo(ruleId))
                            .and(RankingDynamicSqlSupport.userId, isEqualTo(userId))
            );

            if (meRowOpt.isPresent()) {
                int myScore = Optional.ofNullable(meRowOpt.get().getCurrentTotalScore()).orElse(0);
                final int myScoreFinal = myScore; // for lambda

                long higher = rankingMapper.count(c ->
                        c.where(RankingDynamicSqlSupport.leaderboardRuleId, isEqualTo(ruleId))
                                .and(RankingDynamicSqlSupport.currentTotalScore, isGreaterThan(myScoreFinal))
                );

                me = LeaderboardEntryResponse.builder()
                        .userId(userId)
                        .nickname(null)
                        .avatarUrl(null)
                        .score(myScore)
                        .rank((int) higher + 1)
                        .build();
            } else {
                // 没上榜记录：按占位策略返回
                me = LeaderboardEntryResponse.builder()
                        .userId(userId)
                        .nickname(null)
                        .avatarUrl(null)
                        .score(0)
                        .rank(null)
                        .build();
            }
        }

        // 4) 榜单总人数
        long totalPlayers = rankingMapper.count(c ->
                c.where(RankingDynamicSqlSupport.leaderboardRuleId, isEqualTo(ruleId))
        );

        // 5) 组合返回
        return LeaderboardPageResponse.builder()
                // 如果 LeaderboardPageResponse 没有 scope 字段，删除这一行即可
                .scope(normalized)
                .topList(topList)
                .me(me)
                .totalPlayers((int) totalPlayers)
                .build();
    }


    @Override
    public List<MatchRecordResponse> getMatchHistory(Long userId, String modeType, int page, int size) {
        return List.of();
    }

    /** 判断该用户的比赛结果：WIN / LOSE / DRAW */
    private String whoResult(SettleMatchRequest req, Long userId) {
        if (req.getWinnerId() == null) return "DRAW";
        return Objects.equals(req.getWinnerId(), userId) ? "WIN" : "LOSE";
    }

    /** 对单个玩家结算（含 exp + score） */
    private void settleForOnePlayer(SettleMatchRequest req,
                                    Long userId,
                                    String result,
                                    boolean isRanked,
                                    Map<String, LeaderboardRule> ruleByType) {

        // 经验变化
        Integer expChange = queryExpChange(req.getModeType(), result);

        // 积分变化（仅 Ranked 模式有积分变化）
        Integer scoreChange = isRanked ? queryScoreChange(req.getModeType(), result) : 0;

        for (LeaderboardRule rule : ruleByType.values()) {
            upsertRankingAndScore(userId, rule, req, result, expChange, scoreChange);
        }
    }

    /** 查询经验变化 */
    private Integer queryExpChange(String modeType, String result) {
        return levelRuleMapper.selectOne(c ->
                c.where(LevelRuleDynamicSqlSupport.modeType, isEqualTo(modeType))
                        .and(LevelRuleDynamicSqlSupport.matchResult, isEqualTo(result))
        ).map(LevelRule::getExpValue).orElse(0);
    }

    /** 查询积分变化 */
    private Integer queryScoreChange(String modeType, String result) {
        return scoreRuleMapper.selectOne(c ->
                c.where(ScoreRuleDynamicSqlSupport.modeType, isEqualTo(modeType))
                        .and(ScoreRuleDynamicSqlSupport.matchResult, isEqualTo(result))
        ).map(ScoreRule::getScoreValue).orElse(0);
    }

    /** 更新排行榜和分数记录 */
    private void upsertRankingAndScore(Long userId,
                                       LeaderboardRule lbRule,
                                       SettleMatchRequest req,
                                       String result,
                                       int expChange,
                                       int scoreChange) {

        // 查现有记录
        Optional<Ranking> opt = rankingMapper.selectOne(c ->
                c.where(RankingDynamicSqlSupport.userId, isEqualTo(userId))
                        .and(RankingDynamicSqlSupport.leaderboardRuleId, isEqualTo(lbRule.getId()))
        );

        Ranking rank = opt.orElseGet(() -> {
            Ranking r = new Ranking();
            r.setUserId(userId);
            r.setLeaderboardRuleId(lbRule.getId());
            r.setTotalExp(0);
            r.setLevelId(1L);
            r.setCurrentTotalScore(0);
            r.setCreatedTime(LocalDateTime.now());
            r.setUpdatedTime(LocalDateTime.now());
            rankingMapper.insertSelective(r);
            return r;
        });

        // 更新经验与等级
        int newExp = rank.getTotalExp() + expChange;
        Long newLevel = calcLevelByExp(newExp);

        // 更新积分
        int newScore = rank.getCurrentTotalScore() + scoreChange;

        // 写回 ranking
        rank.setTotalExp(newExp);
        rank.setLevelId(newLevel);
        rank.setCurrentTotalScore(newScore);
        rank.setUpdatedTime(LocalDateTime.now());
        rankingMapper.updateByPrimaryKeySelective(rank);

        // 写入 score 表（单场记录）
        Score s = new Score();
        s.setLeaderboardRuleId(lbRule.getId());
        s.setUserId(userId);
        s.setMatchId(req.getMatchId());
        s.setRuleId(null); // 若需追踪规则 id 可填
        s.setScoreChange(scoreChange);
        s.setFinalScore(newScore);
        s.setMatchResult(result);
        s.setCreatedTime(LocalDateTime.now());
        s.setUpdatedTime(LocalDateTime.now());
        scoreMapper.insertSelective(s);
    }

    /** 根据累计经验计算等级 */
    private Long calcLevelByExp(int exp) {
        List<Level> levels = levelMapper.select(c -> c);
        long bestId = 1L;
        int bestReq = Integer.MIN_VALUE;
        for (Level lv : levels) {
            if (lv.getExpRequired() != null && lv.getExpRequired() <= exp && lv.getExpRequired() > bestReq) {
                bestReq = lv.getExpRequired();
                bestId = lv.getId();
            }
        }
        return bestId;
    }

}
