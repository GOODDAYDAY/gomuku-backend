package com.goody.nus.se.gomoku.gomoku.model.dao;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import java.time.LocalDateTime;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ExampleDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    public static final Example example = new Example();

    /**
     * Database Column Remarks:
     *   主键id
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: example.id")
    public static final SqlColumn<Long> id = example.id;

    /**
     * Database Column Remarks:
     *   创建时间
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: example.created")
    public static final SqlColumn<LocalDateTime> created = example.created;

    /**
     * Database Column Remarks:
     *   更新时间
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: example.updated")
    public static final SqlColumn<LocalDateTime> updated = example.updated;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    public static final class Example extends AliasableSqlTable<Example> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT);

        public final SqlColumn<LocalDateTime> created = column("created", JDBCType.TIMESTAMP);

        public final SqlColumn<LocalDateTime> updated = column("updated", JDBCType.TIMESTAMP);

        public Example() {
            super("example", Example::new);
        }
    }
}
