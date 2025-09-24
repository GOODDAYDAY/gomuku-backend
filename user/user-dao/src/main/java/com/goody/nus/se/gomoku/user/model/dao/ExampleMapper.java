package com.goody.nus.se.gomoku.user.model.dao;

import com.goody.nus.se.gomoku.user.model.entity.Example;
import jakarta.annotation.Generated;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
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

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static com.goody.nus.se.gomoku.user.model.dao.ExampleDynamicSqlSupport.created;
import static com.goody.nus.se.gomoku.user.model.dao.ExampleDynamicSqlSupport.example;
import static com.goody.nus.se.gomoku.user.model.dao.ExampleDynamicSqlSupport.id;
import static com.goody.nus.se.gomoku.user.model.dao.ExampleDynamicSqlSupport.updated;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

@Mapper
public interface ExampleMapper extends CommonCountMapper, CommonDeleteMapper, CommonInsertMapper<Example>, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    BasicColumn[] selectList = BasicColumn.columnList(id, created, updated);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ExampleResult", value = {
        @Result(column="id", property="id", jdbcType=JdbcType.BIGINT, id=true),
        @Result(column="created", property="created", jdbcType=JdbcType.TIMESTAMP),
        @Result(column="updated", property="updated", jdbcType=JdbcType.TIMESTAMP)
    })
    List<Example> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ExampleResult")
    Optional<Example> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, example, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, example, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int insert(Example row) {
        return MyBatis3Utils.insert(this::insert, row, example, c ->
            c.map(id).toProperty("id")
            .map(created).toProperty("created")
            .map(updated).toProperty("updated")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int insertMultiple(Collection<Example> records) {
        return MyBatis3Utils.insertMultiple(this::insertMultiple, records, example, c ->
            c.map(id).toProperty("id")
            .map(created).toProperty("created")
            .map(updated).toProperty("updated")
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int insertSelective(Example row) {
        return MyBatis3Utils.insert(this::insert, row, example, c ->
            c.map(id).toPropertyWhenPresent("id", row::getId)
            .map(created).toPropertyWhenPresent("created", row::getCreated)
            .map(updated).toPropertyWhenPresent("updated", row::getUpdated)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default Optional<Example> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, example, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default List<Example> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, example, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default List<Example> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, example, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default Optional<Example> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, example, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    static UpdateDSL<UpdateModel> updateAllColumns(Example row, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(created).equalTo(row::getCreated)
                .set(updated).equalTo(row::getUpdated);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    static UpdateDSL<UpdateModel> updateSelectiveColumns(Example row, UpdateDSL<UpdateModel> dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(created).equalToWhenPresent(row::getCreated)
                .set(updated).equalToWhenPresent(row::getUpdated);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int updateByPrimaryKey(Example row) {
        return update(c ->
            c.set(created).equalTo(row::getCreated)
            .set(updated).equalTo(row::getUpdated)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source Table: example")
    default int updateByPrimaryKeySelective(Example row) {
        return update(c ->
            c.set(created).equalToWhenPresent(row::getCreated)
            .set(updated).equalToWhenPresent(row::getUpdated)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Insert({"<script>" +
            " INSERT IGNORE INTO example" +
            " (`id`, `created`, `updated`)" +
            " VALUES" +
            "(#{item.id}, #{item.created}, #{item.updated})" +
            "</script>"})
    void insertIgnoreCustom(@Param("item") Example record);

    @Insert({"<script>" +
            " INSERT IGNORE INTO example" +
            " (`id`, `created`, `updated`)" +
            " VALUES" +
            "<foreach collection='items' item='item' separator=','>" +
            "(#{item.id}, #{item.created}, #{item.updated})" +
            "</foreach> " +
            "</script>"})
    void insertIgnoreBatchCustom(@Param("items") Collection<Example> records);

    @Insert({"<script>" +
            " INSERT INTO example" +
            "(`id`, `created`, `updated`)" +
            " VALUES" +
            "(#{item.id}, #{item.created}, #{item.updated})" +
            " AS r" +
            " ON DUPLICATE KEY UPDATE" +
            "  created = r.created, updated = r.updated" +
            "</script>"})
    void insertOnDuplicateKeyCustom(@Param("item") Example record);

    @Insert({"<script>" +
            " INSERT INTO example" +
            " (`id`, `created`, `updated`)" +
            " values" +
            "<foreach collection='items' item='item' separator=','>" +
            "(#{item.id}, #{item.created}, #{item.updated})" +
            "</foreach> " +
            " AS r" +
            " ON DUPLICATE KEY UPDATE" +
            "  created = r.created, updated = r.updated" +
            "</script>"})
    void insertOnDuplicateKeyBatchCustom(@Param("items") Collection<Example> records);

    @Insert({"<script>" +
            " REPLACE INTO example" +
            " (`id`, `created`, `updated`)" +
            " VALUES" +
            "(#{item.id}, #{item.created}, #{item.updated})" +
            "</script>"})
    void replaceIntoCustom(@Param("item") Example record);

    @Insert({"<script>" +
            " REPLACE INTO example" +
            " (`id`, `created`, `updated`)" +
            " VALUES" +
            "<foreach collection='items' item='item' separator=','>" +
            "(#{item.id}, #{item.created}, #{item.updated})" +
            "</foreach> " +
            "</script>"})
    void replaceIntoBatchCustom(@Param("items") Collection<Example> records);
}
