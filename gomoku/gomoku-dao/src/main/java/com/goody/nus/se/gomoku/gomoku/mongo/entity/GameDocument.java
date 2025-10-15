package com.goody.nus.se.gomoku.gomoku.mongo.entity;

import com.goody.nus.se.gomoku.gomoku.enums.GameStatus;
import com.goody.nus.se.gomoku.gomoku.enums.PlayerColor;
import com.goody.nus.se.gomoku.gomoku.model.GameAction;
import com.goody.nus.se.gomoku.gomoku.model.GameStateSnapshot;
import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB document for game state
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "games")
public class GameDocument {

    /**
     * Room ID as primary key
     */
    @Id
    private Long roomId;

    /**
     * Black player ID
     */
    @Nullable
    private Long blackPlayerId;

    /**
     * White player ID
     */
    @Nullable
    private Long whitePlayerId;

    /**
     * Black player ready status
     */
    private Boolean blackReady;

    /**
     * White player ready status
     */
    private Boolean whiteReady;

    /**
     * Current state snapshot
     */
    private GameStateSnapshot currentState;

    /**
     * Last action (for frontend diff detection)
     */
    private GameAction lastAction;

    /**
     * Action history (for replay functionality)
     */
    @Builder.Default
    private List<GameAction> actionHistory = new ArrayList<>();

    /**
     * Version for optimistic locking and state tracking
     */
    private Long version;

    /**
     * Game creation time
     */
    private Long createTime;

    /**
     * Last update time
     */
    private Long updateTime;

    /**
     * Game status
     */
    private GameStatus status;

    /**
     * Draw proposer color (null if no pending draw proposal)
     * Used to track who proposed a draw and validate responses
     */
    private PlayerColor drawProposerColor;

    /**
     * Undo proposer color (null if no pending undo proposal)
     * Used to track who proposed an undo and validate responses
     */
    private PlayerColor undoProposerColor;

    /**
     * Create a new game document for a room
     */
    public static GameDocument createNewGameWithRandomBlack(Long roomId, Long playerId) {
        long now = System.currentTimeMillis();
        final boolean isBlack = now % 2 == 0;
        return GameDocument.builder()
                .roomId(roomId)
                .blackPlayerId(isBlack ? playerId : null)
                .whitePlayerId(isBlack ? null : playerId)
                .blackReady(false)
                .whiteReady(false)
                .currentState(GameStateSnapshot.createEmpty())
                .lastAction(null)
                .actionHistory(new ArrayList<>())
                .version(0L)
                .createTime(now)
                .updateTime(now)
                .status(GameStatus.WAITING)
                .drawProposerColor(null)
                .undoProposerColor(null)
                .build();
    }

    /**
     * Add action to history
     */
    public void addActionToHistory(GameAction action) {
        if (this.actionHistory == null) {
            this.actionHistory = new ArrayList<>();
        }
        this.actionHistory.add(action);
    }

    /**
     * Clear draw proposal
     */
    public void clearDrawProposal() {
        this.drawProposerColor = null;
    }

    /**
     * Check if there's a pending draw proposal
     */
    public boolean hasPendingDrawProposal() {
        return this.drawProposerColor != null;
    }

    /**
     * Clear undo proposal
     */
    public void clearUndoProposal() {
        this.undoProposerColor = null;
    }

    /**
     * Check if there's a pending undo proposal
     */
    public boolean hasPendingUndoProposal() {
        return this.undoProposerColor != null;
    }
}
