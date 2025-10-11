package com.goody.nus.se.gomoku.ranking.model.dao.typehandler;

import com.goody.nus.se.gomoku.ranking.common.ModeType;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;

public class ModeTypeHandler extends BaseTypeHandler<ModeType> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, ModeType parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.name());
    }
    @Override public ModeType getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String v = rs.getString(columnName); return v == null ? null : ModeType.valueOf(v);
    }
    @Override public ModeType getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String v = rs.getString(columnIndex); return v == null ? null : ModeType.valueOf(v);
    }
    @Override public ModeType getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String v = cs.getString(columnIndex); return v == null ? null : ModeType.valueOf(v);
    }
}
