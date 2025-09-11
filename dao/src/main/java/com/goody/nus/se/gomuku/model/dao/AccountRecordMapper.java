package com.goody.nus.se.gomuku.model.dao;

import static com.goody.nus.se.gomuku.model.dao.AccountRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import com.goody.nus.se.gomuku.model.entity.AccountRecord;
import jakarta.annotation.Generated;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.dynamic.sql.BasicColumn;
import org.mybatis.dynamic.sql.delete.DeleteDSLCompleter;
import org.mybatis.dynamic.sql.select.CountDSLCompleter;
import org.mybatis.dynamic.sql.select.SelectDSLCompleter;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.mybatis.dynamic.sql.update.UpdateDSL;
import org.mybatis.dynamic.sql.update.UpdateDSLCompleter;
import org.mybatis.dynamic.sql.update.UpdateModel;
import org.mybatis.dynamic.sql.util.SqlProviderAdapter;
import org.mybatis.dynamic.sql.util.mybatis3.CommonCountMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonDeleteMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonInsertMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonUpdateMapper;
import org.mybatis.dynamic.sql.util.mybatis3.MyBatis3Utils;

@Mapper
public interface AccountRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonInsertMapper<AccountRecord>, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    BasicColumn[] selectList = BasicColumn.columnList(id, userId, type, bizType, bizId, limitAccountId, value, originalAvailable, currentAvailable, description, created, updated, tenantId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="AccountRecordResult", value = {
        @Result(column="id", property="id", jdbcType=JdbcType.BIGINT, id=true),
        @Result(column="user_id", property="userId", jdbcType=JdbcType.BIGINT),
        @Result(column="type", property="type", jdbcType=JdbcType.TINYINT),
        @Result(column="biz_type", property="bizType", jdbcType=JdbcType.TINYINT),
        @Result(column="biz_id", property="bizId", jdbcType=JdbcType.BIGINT),
        @Result(column="limit_account_id", property="limitAccountId", jdbcType=JdbcType.BIGINT),
        @Result(column="value", property="value", jdbcType=JdbcType.BIGINT),
        @Result(column="original_available", property="originalAvailable", jdbcType=JdbcType.BIGINT),
        @Result(column="current_available", property="currentAvailable", jdbcType=JdbcType.BIGINT),
        @Result(column="description", property="description", jdbcType=JdbcType.VARCHAR),
        @Result(column="created", property="created", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="updated", property="updated", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="tenant_id", property="tenantId", jdbcType=JdbcType.BIGINT)
    })
    List<AccountRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("AccountRecordResult")
    Optional<AccountRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, accountRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, accountRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int insert(AccountRecord row) {
        return MyBatis3Utils.insert(this::insert, row, accountRecord, c ->
            c.map(id).toProperty("id")
            .map(userId).toProperty("userId")
            .map(type).toProperty("type")
            .map(bizType).toProperty("bizType")
            .map(bizId).toProperty("bizId")
            .map(limitAccountId).toProperty("limitAccountId")
            .map(value).toProperty("value")
            .map(originalAvailable).toProperty("originalAvailable")
            .map(currentAvailable).toProperty("currentAvailable")
            .map(description).toProperty("description")
            .map(created).toProperty("created")
            .map(updated).toProperty("updated")
            .map(tenantId).toProperty("tenantId")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int insertMultiple(Collection<AccountRecord> records) {
        return MyBatis3Utils.insertMultiple(this::insertMultiple, records, accountRecord, c ->
            c.map(id).toProperty("id")
            .map(userId).toProperty("userId")
            .map(type).toProperty("type")
            .map(bizType).toProperty("bizType")
            .map(bizId).toProperty("bizId")
            .map(limitAccountId).toProperty("limitAccountId")
            .map(value).toProperty("value")
            .map(originalAvailable).toProperty("originalAvailable")
            .map(currentAvailable).toProperty("currentAvailable")
            .map(description).toProperty("description")
            .map(created).toProperty("created")
            .map(updated).toProperty("updated")
            .map(tenantId).toProperty("tenantId")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int insertSelective(AccountRecord row) {
        return MyBatis3Utils.insert(this::insert, row, accountRecord, c ->
            c.map(id).toPropertyWhenPresent("id", row::getId)
            .map(userId).toPropertyWhenPresent("userId", row::getUserId)
            .map(type).toPropertyWhenPresent("type", row::getType)
            .map(bizType).toPropertyWhenPresent("bizType", row::getBizType)
            .map(bizId).toPropertyWhenPresent("bizId", row::getBizId)
            .map(limitAccountId).toPropertyWhenPresent("limitAccountId", row::getLimitAccountId)
            .map(value).toPropertyWhenPresent("value", row::getValue)
            .map(originalAvailable).toPropertyWhenPresent("originalAvailable", row::getOriginalAvailable)
            .map(currentAvailable).toPropertyWhenPresent("currentAvailable", row::getCurrentAvailable)
            .map(description).toPropertyWhenPresent("description", row::getDescription)
            .map(created).toPropertyWhenPresent("created", row::getCreated)
            .map(updated).toPropertyWhenPresent("updated", row::getUpdated)
            .map(tenantId).toPropertyWhenPresent("tenantId", row::getTenantId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default Optional<AccountRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, accountRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default List<AccountRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, accountRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default List<AccountRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, accountRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default Optional<AccountRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, accountRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    static UpdateDSL<UpdateModel> updateAllColumns(AccountRecord row, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(userId).equalTo(row::getUserId)
                .set(type).equalTo(row::getType)
                .set(bizType).equalTo(row::getBizType)
                .set(bizId).equalTo(row::getBizId)
                .set(limitAccountId).equalTo(row::getLimitAccountId)
                .set(value).equalTo(row::getValue)
                .set(originalAvailable).equalTo(row::getOriginalAvailable)
                .set(currentAvailable).equalTo(row::getCurrentAvailable)
                .set(description).equalTo(row::getDescription)
                .set(created).equalTo(row::getCreated)
                .set(updated).equalTo(row::getUpdated)
                .set(tenantId).equalTo(row::getTenantId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    static UpdateDSL<UpdateModel> updateSelectiveColumns(AccountRecord row, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(userId).equalToWhenPresent(row::getUserId)
                .set(type).equalToWhenPresent(row::getType)
                .set(bizType).equalToWhenPresent(row::getBizType)
                .set(bizId).equalToWhenPresent(row::getBizId)
                .set(limitAccountId).equalToWhenPresent(row::getLimitAccountId)
                .set(value).equalToWhenPresent(row::getValue)
                .set(originalAvailable).equalToWhenPresent(row::getOriginalAvailable)
                .set(currentAvailable).equalToWhenPresent(row::getCurrentAvailable)
                .set(description).equalToWhenPresent(row::getDescription)
                .set(created).equalToWhenPresent(row::getCreated)
                .set(updated).equalToWhenPresent(row::getUpdated)
                .set(tenantId).equalToWhenPresent(row::getTenantId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int updateByPrimaryKey(AccountRecord row) {
        return update(c ->
            c.set(userId).equalTo(row::getUserId)
            .set(type).equalTo(row::getType)
            .set(bizType).equalTo(row::getBizType)
            .set(bizId).equalTo(row::getBizId)
            .set(limitAccountId).equalTo(row::getLimitAccountId)
            .set(value).equalTo(row::getValue)
            .set(originalAvailable).equalTo(row::getOriginalAvailable)
            .set(currentAvailable).equalTo(row::getCurrentAvailable)
            .set(description).equalTo(row::getDescription)
            .set(created).equalTo(row::getCreated)
            .set(updated).equalTo(row::getUpdated)
            .set(tenantId).equalTo(row::getTenantId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: account_record")
    default int updateByPrimaryKeySelective(AccountRecord row) {
        return update(c ->
            c.set(userId).equalToWhenPresent(row::getUserId)
            .set(type).equalToWhenPresent(row::getType)
            .set(bizType).equalToWhenPresent(row::getBizType)
            .set(bizId).equalToWhenPresent(row::getBizId)
            .set(limitAccountId).equalToWhenPresent(row::getLimitAccountId)
            .set(value).equalToWhenPresent(row::getValue)
            .set(originalAvailable).equalToWhenPresent(row::getOriginalAvailable)
            .set(currentAvailable).equalToWhenPresent(row::getCurrentAvailable)
            .set(description).equalToWhenPresent(row::getDescription)
            .set(created).equalToWhenPresent(row::getCreated)
            .set(updated).equalToWhenPresent(row::getUpdated)
            .set(tenantId).equalToWhenPresent(row::getTenantId)
            .where(id, isEqualTo(row::getId))
        );
    }
}