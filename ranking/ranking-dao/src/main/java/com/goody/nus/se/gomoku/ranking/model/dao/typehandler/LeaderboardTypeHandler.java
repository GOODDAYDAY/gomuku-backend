package com.goody.nus.se.gomoku.ranking.model.dao.typehandler;

import com.goody.nus.se.gomoku.ranking.common.LeaderboardType;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;

public class LeaderboardTypeHandler extends BaseTypeHandler<LeaderboardType> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, LeaderboardType parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.name());
    }
    @Override public LeaderboardType getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String v = rs.getString(columnName); return v == null ? null : LeaderboardType.valueOf(v);
    }
    @Override public LeaderboardType getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String v = rs.getString(columnIndex); return v == null ? null : LeaderboardType.valueOf(v);
    }
    @Override public LeaderboardType getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String v = cs.getString(columnIndex); return v == null ? null : LeaderboardType.valueOf(v);
    }
}