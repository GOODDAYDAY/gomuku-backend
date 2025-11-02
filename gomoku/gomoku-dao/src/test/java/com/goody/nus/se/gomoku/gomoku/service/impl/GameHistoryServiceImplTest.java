package com.goody.nus.se.gomoku.gomoku.service.impl;

import com.goody.nus.se.gomoku.gomoku.enums.GameStatus;
import com.goody.nus.se.gomoku.gomoku.model.GameStateSnapshot;
import com.goody.nus.se.gomoku.gomoku.mongo.entity.GameDocument;
import com.goody.nus.se.gomoku.gomoku.mongo.entity.GameHistoryDocument;
import com.goody.nus.se.gomoku.gomoku.mongo.repository.GameHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link GameHistoryServiceImpl}
 *
 * @author Claude
 * @version 1.0
 */
class GameHistoryServiceImplTest {

    @Mock
    private GameHistoryRepository gameHistoryRepository;

    @InjectMocks
    private GameHistoryServiceImpl gameHistoryService;

    private GameDocument testGameDoc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testGameDoc = GameDocument.builder()
                .roomId(1L)
                .blackPlayerId(100L)
                .whitePlayerId(200L)
                .status(GameStatus.FINISHED)
                .currentState(GameStateSnapshot.createEmpty(15))
                .build();
    }

    // ==================== ArchiveGame Tests ====================

    @Test
    void archiveGame_withValidGame_shouldSaveAndReturn() {
        // Given
        Integer gameNumber = 1;
        String endReason = "Win by five in a row";

        GameHistoryDocument expectedHistory = GameHistoryDocument.fromGameDocument(testGameDoc, gameNumber, endReason);
        expectedHistory.setId("history123");

        when(gameHistoryRepository.save(any(GameHistoryDocument.class))).thenReturn(expectedHistory);

        // When
        GameHistoryDocument result = gameHistoryService.archiveGame(testGameDoc, gameNumber, endReason);

        // Then
        assertNotNull(result);
        assertEquals("history123", result.getId());
        assertEquals(testGameDoc.getRoomId(), result.getRoomId());
        assertEquals(gameNumber, result.getGameNumber());
        assertEquals(endReason, result.getEndReason());

        ArgumentCaptor<GameHistoryDocument> captor = ArgumentCaptor.forClass(GameHistoryDocument.class);
        verify(gameHistoryRepository, times(1)).save(captor.capture());

        GameHistoryDocument saved = captor.getValue();
        assertEquals(testGameDoc.getRoomId(), saved.getRoomId());
        assertEquals(gameNumber, saved.getGameNumber());
        assertEquals(endReason, saved.getEndReason());
    }

    @Test
    void archiveGame_withGameNumber_shouldStoreCorrectNumber() {
        // Given
        Integer gameNumber = 5;
        String endReason = "Surrender";

        GameHistoryDocument mockHistory = new GameHistoryDocument();
        mockHistory.setGameNumber(gameNumber);

        when(gameHistoryRepository.save(any(GameHistoryDocument.class))).thenReturn(mockHistory);

        // When
        GameHistoryDocument result = gameHistoryService.archiveGame(testGameDoc, gameNumber, endReason);

        // Then
        assertEquals(gameNumber, result.getGameNumber());
        verify(gameHistoryRepository, times(1)).save(any(GameHistoryDocument.class));
    }

    @Test
    void archiveGame_withDifferentEndReasons_shouldStoreThem() {
        // Given
        String[] endReasons = {"Win by five", "Timeout", "Surrender", "Draw agreed"};

        for (String endReason : endReasons) {
            GameHistoryDocument mockHistory = new GameHistoryDocument();
            mockHistory.setEndReason(endReason);

            when(gameHistoryRepository.save(any(GameHistoryDocument.class))).thenReturn(mockHistory);

            // When
            GameHistoryDocument result = gameHistoryService.archiveGame(testGameDoc, 1, endReason);

            // Then
            assertEquals(endReason, result.getEndReason());
        }

        verify(gameHistoryRepository, times(endReasons.length)).save(any(GameHistoryDocument.class));
    }

    // ==================== GetHistoryByRoomId Tests ====================

    @Test
    void getHistoryByRoomId_withExistingHistory_shouldReturnList() {
        // Given
        Long roomId = 1L;
        List<GameHistoryDocument> mockHistory = Arrays.asList(
                createMockHistory(roomId, 1, "Win"),
                createMockHistory(roomId, 2, "Draw"),
                createMockHistory(roomId, 3, "Surrender")
        );

        when(gameHistoryRepository.findByRoomIdOrderByGameNumberAsc(roomId)).thenReturn(mockHistory);

        // When
        List<GameHistoryDocument> result = gameHistoryService.getHistoryByRoomId(roomId);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(1, result.get(0).getGameNumber());
        assertEquals(2, result.get(1).getGameNumber());
        assertEquals(3, result.get(2).getGameNumber());

        verify(gameHistoryRepository, times(1)).findByRoomIdOrderByGameNumberAsc(roomId);
    }

    @Test
    void getHistoryByRoomId_withNoHistory_shouldReturnEmptyList() {
        // Given
        Long roomId = 999L;
        when(gameHistoryRepository.findByRoomIdOrderByGameNumberAsc(roomId)).thenReturn(Arrays.asList());

        // When
        List<GameHistoryDocument> result = gameHistoryService.getHistoryByRoomId(roomId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(gameHistoryRepository, times(1)).findByRoomIdOrderByGameNumberAsc(roomId);
    }

    @Test
    void getHistoryByRoomId_shouldReturnOrderedByGameNumber() {
        // Given
        Long roomId = 2L;
        List<GameHistoryDocument> mockHistory = Arrays.asList(
                createMockHistory(roomId, 1, "Win"),
                createMockHistory(roomId, 2, "Win"),
                createMockHistory(roomId, 3, "Draw")
        );

        when(gameHistoryRepository.findByRoomIdOrderByGameNumberAsc(roomId)).thenReturn(mockHistory);

        // When
        List<GameHistoryDocument> result = gameHistoryService.getHistoryByRoomId(roomId);

        // Then
        for (int i = 0; i < result.size() - 1; i++) {
            assertTrue(result.get(i).getGameNumber() < result.get(i + 1).getGameNumber());
        }

        verify(gameHistoryRepository, times(1)).findByRoomIdOrderByGameNumberAsc(roomId);
    }

    // ==================== GetGameByRoomIdAndNumber Tests ====================

    @Test
    void getGameByRoomIdAndNumber_withExistingGame_shouldReturnOptional() {
        // Given
        Long roomId = 1L;
        Integer gameNumber = 2;
        GameHistoryDocument mockHistory = createMockHistory(roomId, gameNumber, "Win");

        when(gameHistoryRepository.findByRoomIdAndGameNumber(roomId, gameNumber))
                .thenReturn(Optional.of(mockHistory));

        // When
        Optional<GameHistoryDocument> result = gameHistoryService.getGameByRoomIdAndNumber(roomId, gameNumber);

        // Then
        assertTrue(result.isPresent());
        assertEquals(roomId, result.get().getRoomId());
        assertEquals(gameNumber, result.get().getGameNumber());

        verify(gameHistoryRepository, times(1)).findByRoomIdAndGameNumber(roomId, gameNumber);
    }

    @Test
    void getGameByRoomIdAndNumber_withNonExistingGame_shouldReturnEmpty() {
        // Given
        Long roomId = 1L;
        Integer gameNumber = 999;

        when(gameHistoryRepository.findByRoomIdAndGameNumber(roomId, gameNumber))
                .thenReturn(Optional.empty());

        // When
        Optional<GameHistoryDocument> result = gameHistoryService.getGameByRoomIdAndNumber(roomId, gameNumber);

        // Then
        assertFalse(result.isPresent());
        verify(gameHistoryRepository, times(1)).findByRoomIdAndGameNumber(roomId, gameNumber);
    }

    @Test
    void getGameByRoomIdAndNumber_withDifferentNumbers_shouldReturnCorrectGame() {
        // Given
        Long roomId = 3L;

        for (int gameNum = 1; gameNum <= 5; gameNum++) {
            GameHistoryDocument mockHistory = createMockHistory(roomId, gameNum, "Win");
            when(gameHistoryRepository.findByRoomIdAndGameNumber(roomId, gameNum))
                    .thenReturn(Optional.of(mockHistory));

            // When
            Optional<GameHistoryDocument> result = gameHistoryService.getGameByRoomIdAndNumber(roomId, gameNum);

            // Then
            assertTrue(result.isPresent());
            assertEquals(gameNum, result.get().getGameNumber());
        }

        verify(gameHistoryRepository, times(5)).findByRoomIdAndGameNumber(eq(roomId), anyInt());
    }

    // ==================== Helper Methods ====================

    private GameHistoryDocument createMockHistory(Long roomId, Integer gameNumber, String endReason) {
        GameHistoryDocument history = new GameHistoryDocument();
        history.setId("history_" + roomId + "_" + gameNumber);
        history.setRoomId(roomId);
        history.setGameNumber(gameNumber);
        history.setEndReason(endReason);
        history.setBlackPlayerId(100L);
        history.setWhitePlayerId(200L);
        return history;
    }
}
