package com.goody.nus.se.gomoku.ranking.model.dao.typehandler;

import com.goody.nus.se.gomoku.ranking.common.MatchResult;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;

public class MatchResultHandler extends BaseTypeHandler<MatchResult> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, MatchResult parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.name());
    }
    @Override public MatchResult getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String v = rs.getString(columnName); return v == null ? null : MatchResult.valueOf(v);
    }
    @Override public MatchResult getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String v = rs.getString(columnIndex); return v == null ? null : MatchResult.valueOf(v);
    }
    @Override public MatchResult getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String v = cs.getString(columnIndex); return v == null ? null : MatchResult.valueOf(v);
    }
}