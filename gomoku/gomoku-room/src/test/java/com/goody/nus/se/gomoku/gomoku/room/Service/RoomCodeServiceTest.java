package com.goody.nus.se.gomoku.gomoku.room.Service;

import com.goody.nus.se.gomoku.gomoku.api.reponse.JoinRoomResponse;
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
        String code = roomCodeService.createRoom();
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
        for (int i = 0; i < 20; i++) {
            String code = roomCodeService.createRoom();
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
        String requestPlayerId = "userX";
        JoinRoomResponse response = roomCodeService.joinRoom(request, requestPlayerId);
        assertThat(response.getStatus()).isEqualTo("notFound");
        assertThat(response.getPlayers()).isNull();
    }

    /**
     * Test the joinRoom method when the room exists but has no players.
     */
    @Test
    void testJoinRoom_Waiting() {
        String roomCode = roomCodeService.createRoom();
        JoinRoomRequest joinRequest = new JoinRoomRequest();
        joinRequest.setRoomCode(roomCode);
        String requestPlayerId = "userX";
        JoinRoomResponse response = roomCodeService.joinRoom(joinRequest, requestPlayerId);
        assertThat(response.getStatus()).isEqualTo("waiting");
        assertThat(response.getPlayers()).isNull();
    }

    /**
     * Test the joinRoom method when the room has one player and a second player joins.
     */
    @Test
    void testJoinRoom_Matched() {
        String roomCode = roomCodeService.createRoom();
        JoinRoomRequest joinRequest = new JoinRoomRequest();
        joinRequest.setRoomCode(roomCode);
        String requestPlayerId = "userA";
        roomCodeService.joinRoom(joinRequest, requestPlayerId);

        JoinRoomRequest request = new JoinRoomRequest();
        request.setRoomCode(roomCode);
        String requestPlayerIdB = "userB";
        JoinRoomResponse response = roomCodeService.joinRoom(request, requestPlayerIdB);
        assertThat(response.getStatus()).isEqualTo("matched");
        assertThat(response.getPlayers()).containsExactlyInAnyOrder("userA", "userB");
    }

    /**
     * Test the joinRoom method when the room is full (two players already present).
     */
    @Test
    void testJoinRoom_Full() {
        String roomCode = roomCodeService.createRoom();
        JoinRoomRequest joinRequestOne = new JoinRoomRequest();
        joinRequestOne.setRoomCode(roomCode);
        String requestPlayerIdA = "userA";
        JoinRoomRequest joinRequestTwo = new JoinRoomRequest();
        joinRequestTwo.setRoomCode(roomCode);
        String requestPlayerIdB = "userB";
        roomCodeService.joinRoom(joinRequestOne, requestPlayerIdA);
        roomCodeService.joinRoom(joinRequestTwo, requestPlayerIdB);

        JoinRoomRequest request = new JoinRoomRequest();
        request.setRoomCode(roomCode);
        String requestPlayerIdC = "userC";
        JoinRoomResponse response = roomCodeService.joinRoom(request, requestPlayerIdC);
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
