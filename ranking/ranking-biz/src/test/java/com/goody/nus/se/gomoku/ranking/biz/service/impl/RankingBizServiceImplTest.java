package com.goody.nus.se.gomoku.ranking.biz.service.impl;

import com.goody.nus.se.gomoku.ranking.TestDbApplication;
import com.goody.nus.se.gomoku.ranking.biz.RankingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Test for RankingBizServiceImpl
 *
 * @author chengmuqin
 * @version 1.0, 2025/10/21
 */

@SpringBootTest(classes = TestDbApplication.class)
class RankingBizServiceImplTest {

    @Autowired
    private RankingService rankingService;

    @Test
    void contextLoads() {
        assertNotNull(rankingService);
    }
}
