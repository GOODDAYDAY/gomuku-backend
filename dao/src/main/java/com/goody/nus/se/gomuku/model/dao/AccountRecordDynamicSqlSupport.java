package com.goody.nus.se.gomuku.model.dao;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import java.time.LocalDateTime;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class AccountRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    public static final AccountRecord accountRecord = new AccountRecord();

    /**
     * Database Column Remarks:
     *   主键id
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.id")
    public static final SqlColumn<Long> id = accountRecord.id;

    /**
     * Database Column Remarks:
     *   用户id
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.user_id")
    public static final SqlColumn<Long> userId = accountRecord.userId;

    /**
     * Database Column Remarks:
     *   资产类型
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.type")
    public static final SqlColumn<Byte> type = accountRecord.type;

    /**
     * Database Column Remarks:
     *   业务类型
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.biz_type")
    public static final SqlColumn<Byte> bizType = accountRecord.bizType;

    /**
     * Database Column Remarks:
     *   业务id
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.biz_id")
    public static final SqlColumn<Long> bizId = accountRecord.bizId;

    /**
     * Database Column Remarks:
     *   关联user_limit_account表的id, 为0表示永久权益
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.limit_account_id")
    public static final SqlColumn<Long> limitAccountId = accountRecord.limitAccountId;

    /**
     * Database Column Remarks:
     *   变更值
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.value")
    public static final SqlColumn<Long> value = accountRecord.value;

    /**
     * Database Column Remarks:
     *   原可用数额
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.original_available")
    public static final SqlColumn<Long> originalAvailable = accountRecord.originalAvailable;

    /**
     * Database Column Remarks:
     *   变更后可用数额
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.current_available")
    public static final SqlColumn<Long> currentAvailable = accountRecord.currentAvailable;

    /**
     * Database Column Remarks:
     *   变更描述
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.description")
    public static final SqlColumn<String> description = accountRecord.description;

    /**
     * Database Column Remarks:
     *   创建时间
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.created")
    public static final SqlColumn<LocalDateTime> created = accountRecord.created;

    /**
     * Database Column Remarks:
     *   更新时间
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.updated")
    public static final SqlColumn<LocalDateTime> updated = accountRecord.updated;

    /**
     * Database Column Remarks:
     *   租户id
     */
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: account_record.tenant_id")
    public static final SqlColumn<Long> tenantId = accountRecord.tenantId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    public static final class AccountRecord extends AliasableSqlTable<AccountRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT);

        public final SqlColumn<Long> userId = column("user_id", JDBCType.BIGINT);

        public final SqlColumn<Byte> type = column("`type`", JDBCType.TINYINT);

        public final SqlColumn<Byte> bizType = column("biz_type", JDBCType.TINYINT);

        public final SqlColumn<Long> bizId = column("biz_id", JDBCType.BIGINT);

        public final SqlColumn<Long> limitAccountId = column("limit_account_id", JDBCType.BIGINT);

        public final SqlColumn<Long> value = column("`value`", JDBCType.BIGINT);

        public final SqlColumn<Long> originalAvailable = column("original_available", JDBCType.BIGINT);

        public final SqlColumn<Long> currentAvailable = column("current_available", JDBCType.BIGINT);

        public final SqlColumn<String> description = column("description", JDBCType.VARCHAR);

        public final SqlColumn<LocalDateTime> created = column("created", JDBCType.TIMESTAMP);

        public final SqlColumn<LocalDateTime> updated = column("updated", JDBCType.TIMESTAMP);

        public final SqlColumn<Long> tenantId = column("tenant_id", JDBCType.BIGINT);

        public AccountRecord() {
            super("account_record", AccountRecord::new);
        }
    }
}