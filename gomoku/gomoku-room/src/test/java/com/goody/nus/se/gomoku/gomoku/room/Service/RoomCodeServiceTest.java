package com.goody.nus.se.gomoku.gomoku.room.Service;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(classes = com.goody.nus.se.gomoku.gomoku.ControllerApplication.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RoomCodeServiceTest {

    @Autowired
    private RoomCodeService roomCodeService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @BeforeEach
    void clearRedis() {
        // 注意：会清空 Redis 数据库
        redisTemplate.getConnectionFactory().getConnection().flushAll();
    }

    @Test
    void testCreateRoomGeneratesValidCode() {
        String code = roomCodeService.createRoom();
        assertThat(code).hasSize(6);
        assertThat(code).matches("\\d{6}");
        assertThat(redisTemplate.hasKey("room:" + code)).isTrue();
    }

    @Test
    void testCreateRoomGeneratesUniqueCodes() {
        Set<String> generatedCodes = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            String code = roomCodeService.createRoom();
            assertThat(generatedCodes).doesNotContain(code);
            generatedCodes.add(code);
        }
    }
}