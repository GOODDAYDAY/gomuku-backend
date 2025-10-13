package com.goody.nus.se.gomoku.gomoku.room.Service;

import com.goody.nus.se.gomoku.gomoku.api.reponse.JoinRoomResponse;
import com.goody.nus.se.gomoku.gomoku.api.request.CreateRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.JoinRoomRequest;
import com.goody.nus.se.gomoku.gomoku.api.request.LeaveRoomRequest;
import com.goody.nus.se.gomoku.gomoku.room.RoomTestApplication;
import com.goody.nus.se.gomoku.redis.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = RoomTestApplication.class)
public class RoomCodeServiceTest {

    @Autowired
    private RoomCodeService roomCodeService;

    @Autowired
    private RedisService redisService;

    @BeforeEach
    void clearRedis() {
        // Warring! Clear Redis before each test
        for (String key : redisService.keys("room:*")) {
            redisService.delete(key);
        }    }

    /**
     * Test the createRoom method to ensure it generates a valid 6-digit code
     * and stores it in Redis with the correct key format.
     */
    @Test
    void testCreateRoomGeneratesValidCode() {
        CreateRoomRequest request = new CreateRoomRequest();
        request.setPlayerId("userA");
        String code = roomCodeService.createRoom(request);
        assertThat(code).hasSize(6);
        assertThat(code).matches("\\d{6}");
        assertThat(redisService.exists("room:" + code)).isTrue();
    }

    /**
     * Test the createRoom method to ensure it generates unique room codes
     * across multiple invocations.
     */
    @Test
    void testCreateRoomGeneratesUniqueCodes() {
        Set<String> generatedCodes = new HashSet<>();
        CreateRoomRequest request = new CreateRoomRequest();
        request.setPlayerId("userA");
        for (int i = 0; i < 20; i++) {
            String code = roomCodeService.createRoom(request);
            assertThat(generatedCodes).doesNotContain(code);
            generatedCodes.add(code);
        }
    }

    /**
     * Test the joinRoom method when the room does not exist.
     */
    @Test
    void testJoinRoom_NotFound() {
        JoinRoomRequest request = new JoinRoomRequest();
        request.setRoomCode("999999");
        request.setPlayerId("userA");
        JoinRoomResponse response = roomCodeService.joinRoom(request);
        assertThat(response.getStatus()).isEqualTo("notFound");
        assertThat(response.getPlayers()).isNull();
    }

    /**
     * Test the joinRoom method when the room exists but has no players.
     */
    @Test
    void testJoinRoom_Waiting() {
        CreateRoomRequest createRequest = new CreateRoomRequest();
        createRequest.setPlayerId("userA");
        String roomCode = roomCodeService.createRoom(createRequest);
        JoinRoomRequest joinRequest = new JoinRoomRequest();
        joinRequest.setRoomCode(roomCode);
        joinRequest.setPlayerId("userA");
        JoinRoomResponse response = roomCodeService.joinRoom(joinRequest);
        assertThat(response.getStatus()).isEqualTo("waiting");
        assertThat(response.getPlayers()).isNull();
    }

    /**
     * Test the joinRoom method when the room has one player and a second player joins.
     */
    @Test
    void testJoinRoom_Matched() {
        CreateRoomRequest createRequest = new CreateRoomRequest();
        createRequest.setPlayerId("userA");
        String roomCode = roomCodeService.createRoom(createRequest);
        JoinRoomRequest joinRequest = new JoinRoomRequest();
        joinRequest.setRoomCode(roomCode);
        joinRequest.setPlayerId("userA");
        roomCodeService.joinRoom(joinRequest);

        JoinRoomRequest request = new JoinRoomRequest();
        request.setRoomCode(roomCode);
        request.setPlayerId("userB");
        JoinRoomResponse response = roomCodeService.joinRoom(request);
        assertThat(response.getStatus()).isEqualTo("matched");
        assertThat(response.getPlayers()).containsExactlyInAnyOrder("userA", "userB");
    }

    /**
     * Test the joinRoom method when the room is full (two players already present).
     */
    @Test
    void testJoinRoom_Full() {
        CreateRoomRequest createRequest = new CreateRoomRequest();
        createRequest.setPlayerId("userA");
        String roomCode = roomCodeService.createRoom(createRequest);
        JoinRoomRequest joinRequestOne = new JoinRoomRequest();
        joinRequestOne.setRoomCode(roomCode);
        joinRequestOne.setPlayerId("userA");
        JoinRoomRequest joinRequestTwo = new JoinRoomRequest();
        joinRequestTwo.setRoomCode(roomCode);
        joinRequestTwo.setPlayerId("userB");
        roomCodeService.joinRoom(joinRequestOne);
        roomCodeService.joinRoom(joinRequestTwo);

        JoinRoomRequest request = new JoinRoomRequest();
        request.setRoomCode(roomCode);
        request.setPlayerId("userC");
        JoinRoomResponse response = roomCodeService.joinRoom(request);
        assertThat(response.getStatus()).isEqualTo("full");
        assertThat(response.getPlayers()).containsExactlyInAnyOrder("userA", "userB");
    }

    /**
     * Test the leaveRoom method to ensure it removes the player and deletes the room when empty.
     */
    @Test
    void testLeaveRoomAndDeleteWhenEmpty() {
        CreateRoomRequest createRequest = new CreateRoomRequest();
        createRequest.setPlayerId("userA");
        String roomCode = roomCodeService.createRoom(createRequest);
        roomCodeService.joinRoom(new JoinRoomRequest(roomCode, "userA"));
        LeaveRoomRequest leaveRequest = new LeaveRoomRequest();
        leaveRequest.setRoomCode(roomCode);
        leaveRequest.setPlayerId("userA");
        roomCodeService.leaveRoom(leaveRequest);

        assertThat(redisService.exists("room:" + roomCode)).isFalse();
    }

}
