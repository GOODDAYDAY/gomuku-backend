package com.goody.nus.se.gomoku.gomoku.service.impl;

import com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum;
import com.goody.nus.se.gomoku.common.exception.BizException;
import com.goody.nus.se.gomoku.gomoku.enums.GameStatus;
import com.goody.nus.se.gomoku.gomoku.mongo.entity.GameDocument;
import com.goody.nus.se.gomoku.gomoku.mongo.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RoomStateServiceImpl
 *
 * <p>Test coverage:
 * <ul>
 *   <li>Initial game state creation</li>
 *   <li>Random color assignment</li>
 *   <li>Idempotency (prevent duplicate creation)</li>
 *   <li>Race condition handling</li>
 *   <li>Error handling</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class RoomStateServiceImplTest {

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private RoomStateServiceImpl roomStateService;

    private Long testRoomId;
    private Long testPlayer1Id;
    private Long testPlayer2Id;

    @BeforeEach
    void setUp() {
        testRoomId = 1001L;
        testPlayer1Id = 2001L;
        testPlayer2Id = 2002L;
    }

    /**
     * Test: Successfully initialize a new game state
     *
     * <p>Verify that:
     * <ul>
     *   <li>GameDocument is created with correct roomId</li>
     *   <li>Both players are assigned (one black, one white)</li>
     *   <li>Initial status is WAITING</li>
     *   <li>Ready flags are false</li>
     *   <li>Document is persisted to MongoDB</li>
     * </ul>
     */
    @Test
    void initializeGameState_Success_CreatesNewDocument() {
        // Arrange
        when(gameRepository.findByRoomId(testRoomId)).thenReturn(Optional.empty());

        GameDocument savedDocument = GameDocument.builder()
                .roomId(testRoomId)
                .blackPlayerId(testPlayer1Id)
                .whitePlayerId(testPlayer2Id)
                .blackReady(false)
                .whiteReady(false)
                .status(GameStatus.WAITING)
                .version(0L)
                .build();

        when(gameRepository.save(any(GameDocument.class))).thenReturn(savedDocument);

        // Act
        GameDocument result = roomStateService.initializeGameState(testRoomId, testPlayer1Id, testPlayer2Id, "RANKED");

        // Assert
        assertNotNull(result);
        assertEquals(testRoomId, result.getRoomId());
        assertEquals(GameStatus.WAITING, result.getStatus());
        assertFalse(result.getBlackReady());
        assertFalse(result.getWhiteReady());

        // Verify both players are assigned (one is black, other is white)
        assertTrue((result.getBlackPlayerId().equals(testPlayer1Id) && result.getWhitePlayerId().equals(testPlayer2Id))
                || (result.getBlackPlayerId().equals(testPlayer2Id) && result.getWhitePlayerId().equals(testPlayer1Id)));

        // Verify repository interactions
        verify(gameRepository).findByRoomId(testRoomId);
        verify(gameRepository).save(any(GameDocument.class));
    }

    /**
     * Test: Idempotency - return existing document if already initialized
     *
     * <p>Verify that:
     * <ul>
     *   <li>If game state already exists, return it without creating a new one</li>
     *   <li>No save operation is performed</li>
     * </ul>
     */
    @Test
    void initializeGameState_Idempotency_ReturnsExistingDocument() {
        // Arrange
        GameDocument existingDocument = GameDocument.builder()
                .roomId(testRoomId)
                .blackPlayerId(testPlayer1Id)
                .whitePlayerId(testPlayer2Id)
                .blackReady(false)
                .whiteReady(false)
                .status(GameStatus.WAITING)
                .version(0L)
                .build();

        when(gameRepository.findByRoomId(testRoomId)).thenReturn(Optional.of(existingDocument));

        // Act
        GameDocument result = roomStateService.initializeGameState(testRoomId, testPlayer1Id, testPlayer2Id, "CASUAL");

        // Assert
        assertNotNull(result);
        assertEquals(testRoomId, result.getRoomId());
        assertSame(existingDocument, result); // Should return the same instance

        // Verify no save operation
        verify(gameRepository).findByRoomId(testRoomId);
        verify(gameRepository, never()).save(any(GameDocument.class));
    }

    /**
     * Test: Handle race condition with DuplicateKeyException
     *
     * <p>Scenario: Two threads try to initialize the same room simultaneously.
     * One succeeds, the other gets DuplicateKeyException.
     *
     * <p>Verify that:
     * <ul>
     *   <li>DuplicateKeyException is caught</li>
     *   <li>Existing document is fetched and returned</li>
     *   <li>No exception is thrown to caller</li>
     * </ul>
     */
    @Test
    void initializeGameState_RaceCondition_HandlesGracefully() {
        // Arrange
        when(gameRepository.findByRoomId(testRoomId))
                .thenReturn(Optional.empty()) // First check: not exists
                .thenReturn(Optional.of(GameDocument.builder() // Second check: exists (after race)
                        .roomId(testRoomId)
                        .blackPlayerId(testPlayer1Id)
                        .whitePlayerId(testPlayer2Id)
                        .status(GameStatus.WAITING)
                        .build()));

        when(gameRepository.save(any(GameDocument.class)))
                .thenThrow(new DuplicateKeyException("Duplicate key"));

        // Act
        GameDocument result = roomStateService.initializeGameState(testRoomId, testPlayer1Id, testPlayer2Id, "PRIVATE");

        // Assert
        assertNotNull(result);
        assertEquals(testRoomId, result.getRoomId());

        // Verify findByRoomId called twice (initial check + recovery)
        verify(gameRepository, times(2)).findByRoomId(testRoomId);
        verify(gameRepository).save(any(GameDocument.class));
    }

    /**
     * Test: Handle save failure with generic exception
     *
     * <p>Verify that:
     * <ul>
     *   <li>Generic exceptions are caught and wrapped in BizException</li>
     *   <li>Proper error code is set</li>
     * </ul>
     */
    @Test
    void initializeGameState_SaveFailure_ThrowsBizException() {
        // Arrange
        when(gameRepository.findByRoomId(testRoomId)).thenReturn(Optional.empty());
        when(gameRepository.save(any(GameDocument.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        BizException exception = assertThrows(BizException.class,
                () -> roomStateService.initializeGameState(testRoomId, testPlayer1Id, testPlayer2Id, "CASUAL"));

        assertEquals(ErrorCodeEnum.UNKNOWN_ERROR, exception.getErrorCode());
        assertNotNull(exception.getArgs());
        assertTrue(exception.getArgs().length > 0);
        assertTrue(exception.getArgs()[0].toString().contains("Failed to initialize game state"));

        verify(gameRepository).findByRoomId(testRoomId);
        verify(gameRepository).save(any(GameDocument.class));
    }

    /**
     * Test: Handle race condition but recovery fails
     *
     * <p>Scenario: DuplicateKeyException occurs, but fetching existing document also fails.
     *
     * <p>Verify that:
     * <ul>
     *   <li>BizException is thrown with appropriate error code</li>
     * </ul>
     */
    @Test
    void initializeGameState_RaceConditionRecoveryFails_ThrowsBizException() {
        // Arrange
        when(gameRepository.findByRoomId(testRoomId))
                .thenReturn(Optional.empty()) // First check: not exists
                .thenReturn(Optional.empty()); // Second check: still not found (weird race condition)

        when(gameRepository.save(any(GameDocument.class)))
                .thenThrow(new DuplicateKeyException("Duplicate key"));

        // Act & Assert
        BizException exception = assertThrows(BizException.class,
                () -> roomStateService.initializeGameState(testRoomId, testPlayer1Id, testPlayer2Id, "RANKED"));

        assertEquals(ErrorCodeEnum.UNKNOWN_ERROR, exception.getErrorCode());
        assertNotNull(exception.getArgs());
        assertTrue(exception.getArgs().length > 0);
        assertTrue(exception.getArgs()[0].toString().contains("Failed to initialize or fetch game state"));

        verify(gameRepository, times(2)).findByRoomId(testRoomId);
        verify(gameRepository).save(any(GameDocument.class));
    }

    /**
     * Test: Verify players are correctly assigned to colors
     *
     * <p>Verify that:
     * <ul>
     *   <li>One player is black, the other is white</li>
     *   <li>No player is left unassigned</li>
     * </ul>
     */
    @Test
    void initializeGameState_PlayerColorAssignment_BothPlayersAssigned() {
        // Arrange
        when(gameRepository.findByRoomId(testRoomId)).thenReturn(Optional.empty());

        GameDocument[] capturedDocument = new GameDocument[1];
        when(gameRepository.save(any(GameDocument.class))).thenAnswer(invocation -> {
            capturedDocument[0] = invocation.getArgument(0);
            return capturedDocument[0];
        });

        // Act
        GameDocument result = roomStateService.initializeGameState(testRoomId, testPlayer1Id, testPlayer2Id, "PRIVATE");

        // Assert
        assertNotNull(result.getBlackPlayerId());
        assertNotNull(result.getWhitePlayerId());
        assertNotEquals(result.getBlackPlayerId(), result.getWhitePlayerId());

        // Verify both players are assigned
        assertTrue(
                (result.getBlackPlayerId().equals(testPlayer1Id) && result.getWhitePlayerId().equals(testPlayer2Id))
                        || (result.getBlackPlayerId().equals(testPlayer2Id) && result.getWhitePlayerId().equals(testPlayer1Id)),
                "Both players should be assigned, one as black and one as white"
        );
    }
}
