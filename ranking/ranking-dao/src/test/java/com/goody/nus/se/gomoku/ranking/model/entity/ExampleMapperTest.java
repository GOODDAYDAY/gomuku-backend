package com.goody.nus.se.gomoku.ranking.model.entity;

import com.goody.nus.se.gomoku.ranking.DbTestBase;
import com.goody.nus.se.gomoku.ranking.model.dao.ExampleMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.goody.nus.se.gomoku.ranking.model.dao.ExampleDynamicSqlSupport.id;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;
import static org.mybatis.dynamic.sql.SqlBuilder.isIn;

/**
 * ExampleMapper Test
 *
 * @author Haotian
 * @version 1.0, 2025/9/24
 */
@Transactional
class ExampleMapperTest extends DbTestBase {

    @Autowired
    private ExampleMapper exampleMapper;

    @Test
    void testInsertSelective() {
        Example example = new Example().withId(2L);

        int result = exampleMapper.insertSelective(example);
        assertEquals(1, result, "Insert selective should affect 1 row");

        Optional<Example> selected = exampleMapper.selectByPrimaryKey(2L);
        assertTrue(selected.isPresent(), "Should find the inserted example");
        assertEquals(2L, selected.get().getId());
    }

    @Test
    void testInsertMultiple() {
        LocalDateTime now = LocalDateTime.now();
        List<Example> examples = Arrays.asList(
                new Example().withId(3L).withCreated(now).withUpdated(now),
                new Example().withId(4L).withCreated(now).withUpdated(now)
        );

        int result = exampleMapper.insertMultiple(examples);
        assertEquals(2, result, "Insert multiple should affect 2 rows");

        List<Example> selected = exampleMapper.select(c -> c.where(id, isIn(3L, 4L)));
        assertEquals(2, selected.size(), "Should find 2 inserted examples");
    }

    @Test
    void testDelete() {
        LocalDateTime now = LocalDateTime.now();
        Example example = new Example()
                .withId(7L)
                .withCreated(now)
                .withUpdated(now);

        exampleMapper.insert(example);

        int result = exampleMapper.deleteByPrimaryKey(7L);
        assertEquals(1, result, "Delete should affect 1 row");

        Optional<Example> deleted = exampleMapper.selectByPrimaryKey(7L);
        assertFalse(deleted.isPresent(), "Should not find deleted example");
    }

    @Test
    void testSelectAll() {
        LocalDateTime now = LocalDateTime.now();
        List<Example> examples = Arrays.asList(
                new Example().withId(8L).withCreated(now).withUpdated(now),
                new Example().withId(9L).withCreated(now).withUpdated(now)
        );

        exampleMapper.insertMultiple(examples);

        List<Example> selected = exampleMapper.select(c -> c);
        assertTrue(selected.size() >= 2, "Should find at least 2 examples");
    }

    @Test
    void testCount() {
        LocalDateTime now = LocalDateTime.now();
        Example example = new Example()
                .withId(10L)
                .withCreated(now)
                .withUpdated(now);

        exampleMapper.insert(example);

        long count = exampleMapper.count(c -> c.where(id, isEqualTo(10L)));
        assertEquals(1, count, "Should count 1 example with id 10");
    }

    @Test
    void testSelectOne() {
        LocalDateTime now = LocalDateTime.now();
        Example example = new Example()
                .withId(11L)
                .withCreated(now)
                .withUpdated(now);

        exampleMapper.insert(example);

        Optional<Example> selected = exampleMapper.selectOne(c ->
                c.where(id, isEqualTo(11L))
        );

        assertTrue(selected.isPresent(), "Should find the example");
        assertEquals(11L, selected.get().getId());
    }
}
