package com.goody.nus.se.gomoku.ranking.model.dao;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import java.time.LocalDateTime;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ScoreRuleDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: score_rule")
    public static final ScoreRule scoreRule = new ScoreRule();

    /**
     * Database Column Remarks:
     *   Primary key
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: score_rule.id")
    public static final SqlColumn<Long> id = scoreRule.id;

    /**
     * Database Column Remarks:
     *   Game mode type
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: score_rule.mode_type")
    public static final SqlColumn<String> modeType = scoreRule.modeType;

    /**
     * Database Column Remarks:
     *   Match result
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: score_rule.match_result")
    public static final SqlColumn<String> matchResult = scoreRule.matchResult;

    /**
     * Database Column Remarks:
     *   Score value change
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: score_rule.score_value")
    public static final SqlColumn<Integer> scoreValue = scoreRule.scoreValue;

    /**
     * Database Column Remarks:
     *   Rule description
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: score_rule.description")
    public static final SqlColumn<String> description = scoreRule.description;

    /**
     * Database Column Remarks:
     *   Creation time
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: score_rule.created_time")
    public static final SqlColumn<LocalDateTime> createdTime = scoreRule.createdTime;

    /**
     * Database Column Remarks:
     *   Update time
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: score_rule.updated_time")
    public static final SqlColumn<LocalDateTime> updatedTime = scoreRule.updatedTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: score_rule")
    public static final class ScoreRule extends AliasableSqlTable<ScoreRule> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT);

        public final SqlColumn<String> modeType = column("mode_type", JDBCType.CHAR);

        public final SqlColumn<String> matchResult = column("match_result", JDBCType.CHAR);

        public final SqlColumn<Integer> scoreValue = column("score_value", JDBCType.INTEGER);

        public final SqlColumn<String> description = column("description", JDBCType.VARCHAR);

        public final SqlColumn<LocalDateTime> createdTime = column("created_time", JDBCType.TIMESTAMP);

        public final SqlColumn<LocalDateTime> updatedTime = column("updated_time", JDBCType.TIMESTAMP);

        public ScoreRule() {
            super("score_rule", ScoreRule::new);
        }
    }
}