package com.goody.nus.se.gomoku.gomoku.game.service.impl;

import com.goody.nus.se.gomoku.common.errorcode.ErrorCodeEnum;
import com.goody.nus.se.gomoku.common.exception.BizException;
import com.goody.nus.se.gomoku.gomoku.api.request.GomokuActionRequest;
import com.goody.nus.se.gomoku.gomoku.api.response.GameStateResponse;
import com.goody.nus.se.gomoku.gomoku.enums.GameStatus;
import com.goody.nus.se.gomoku.gomoku.enums.PlayerColor;
import com.goody.nus.se.gomoku.gomoku.game.chain.execute.ExecuteChainHandler;
import com.goody.nus.se.gomoku.gomoku.game.chain.validate.ValidateChainHandler;
import com.goody.nus.se.gomoku.gomoku.game.service.IGameService;
import com.goody.nus.se.gomoku.gomoku.model.GameAction;
import com.goody.nus.se.gomoku.gomoku.mongo.entity.GameDocument;
import com.goody.nus.se.gomoku.gomoku.mongo.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Game service implementation using Chain of Responsibility pattern
 *
 * <p>This service handles Gomoku game logic with the following design:
 * <ul>
 *   <li>Action + Snapshot Pattern: Separates game actions from state snapshots</li>
 *   <li>Chain of Responsibility: Modular validation and processing handlers</li>
 *   <li>MongoDB Storage: Persistent game state with roomId as key</li>
 *   <li>Ready Mechanism: Two-phase game start (WAITING -> PLAYING)</li>
 * </ul>
 *
 * @author Goody
 * @version 1.0
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements IGameService {

    private final GameRepository gameRepository;
    private final ValidateChainHandler validateChainHandler;
    private final ExecuteChainHandler executeChainHandler;

    /**
     * Execute a game action and return the updated game state
     *
     * <p>Processing flow:
     * <ol>
     *   <li>Load game document from MongoDB by roomId</li>
     *   <li>Validate player belongs to the game</li>
     *   <li>Build GameAction with player color and timestamp</li>
     *   <li>Execute appropriate handler chain based on action type</li>
     *   <li>Validate chain execution result</li>
     *   <li>Update game document with new state and action</li>
     *   <li>Save to MongoDB</li>
     *   <li>Return updated state to frontend</li>
     * </ol>
     *
     * @param roomId   Room ID (game identifier)
     * @param playerId Player ID (from URL parameter, authenticated)
     * @param request  Action request containing action type and optional position
     * @return GameStateResponse with current state, last action, and ready status
     * @throws BizException if game not found, player not in game, or action invalid
     */
    @Override
    public GameStateResponse executeAction(Long roomId, Long playerId, GomokuActionRequest request) {
        // TODO(haotian): 2025/10/14 query room data to check if room exists
        // 1. Load game document
        // null when starting a new game (handled by controller)
        GameDocument game = gameRepository.findByRoomId(roomId)
                // create new game if not found
                .orElse(GameDocument.createNewGameWithRandomBlack(roomId, playerId));

        // 2. Validate player belongs to game
        validatePlayer(game, playerId);

        // 3. Build action
        GameAction action = buildAction(request, playerId, game);

        // 4. Execute validation chain
        final boolean validate = validateChainHandler.handle(game, action);
        if (!validate) {
            throw new BizException(ErrorCodeEnum.INVALID_GAME_ACTION, action);
        }

        // 5. Execute execute chain
        executeChainHandler.handle(game, action);

        // 6. Save to MongoDB
        gameRepository.save(game);

        // 7. Return response
        return toResponse(game);
    }

    /**
     * Query current game state without modification
     *
     * <p>Used by frontend polling to fetch latest game state.
     * This is a read-only operation that validates player access.
     *
     * @param roomId   Room ID (game identifier)
     * @param playerId Player ID (for access validation)
     * @return GameStateResponse with current state, last action, and ready status
     * @throws BizException if game not found or player not in game
     */
    @Override
    public GameStateResponse getState(Long roomId, Long playerId) {
        GameDocument game = gameRepository.findByRoomId(roomId)
                .orElseThrow(() -> new BizException(ErrorCodeEnum.GAME_NOT_FOUND, roomId));

        validatePlayer(game, playerId);

        return toResponse(game);
    }

    /**
     * Build GameAction object from request
     *
     * <p>Enriches the frontend request with:
     * <ul>
     *   <li>Player color (determined by player ID)</li>
     *   <li>Current timestamp (for timeout detection)</li>
     * </ul>
     *
     * @param request  Frontend action request (type + optional position)
     * @param playerId Player ID
     * @param game     Current game document
     * @return Complete GameAction ready for processing
     */
    private GameAction buildAction(GomokuActionRequest request, Long playerId, GameDocument game) {
        return GameAction.builder()
                .type(request.getType())
                .playerId(playerId)
                .position(request.getPosition())
                .color(getPlayerColor(game, playerId))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * Validate that player belongs to this game
     *
     * @param game     Game document
     * @param playerId Player ID to validate
     * @throws BizException if player is not black or white player in this game
     */
    private void validatePlayer(GameDocument game, Long playerId) {
        if (game.getStatus() == GameStatus.WAITING) {
            // allow any player to join when waiting
            return;
        }

        boolean isValidPlayer = playerId.equals(game.getBlackPlayerId()) ||
                playerId.equals(game.getWhitePlayerId());

        if (!isValidPlayer) {
            throw new BizException(ErrorCodeEnum.PLAYER_NOT_IN_GAME, playerId, game.getRoomId());
        }
    }

    /**
     * Get player color by player ID
     *
     * @param game     Game document
     * @param playerId Player ID
     * @return PlayerColor (BLACK or WHITE)
     * @throws BizException if player is not in this game
     */
    private PlayerColor getPlayerColor(GameDocument game, Long playerId) {
        if (playerId.equals(game.getBlackPlayerId())) {
            return PlayerColor.BLACK;
        } else if (playerId.equals(game.getWhitePlayerId())) {
            return PlayerColor.WHITE;
        } else if (game.getStatus() == GameStatus.WAITING && game.getBlackPlayerId() == null) {
            return PlayerColor.BLACK;
        } else if (game.getStatus() == GameStatus.WAITING && game.getWhitePlayerId() == null) {
            return PlayerColor.WHITE;
        }
        throw new BizException(ErrorCodeEnum.PLAYER_NOT_IN_GAME, playerId, game.getRoomId());
    }

    /**
     * Convert GameDocument to GameStateResponse
     *
     * @param game Game document
     * @return GameStateResponse
     */
    private GameStateResponse toResponse(GameDocument game) {
        return GameStateResponse.builder()
                .roomId(game.getRoomId())
                .blackPlayerId(game.getBlackPlayerId())
                .whitePlayerId(game.getWhitePlayerId())
                .blackReady(game.getBlackReady())
                .whiteReady(game.getWhiteReady())
                .currentState(game.getCurrentState())
                .lastAction(game.getLastAction())
                .actionHistory(game.getActionHistory())
                .version(game.getVersion())
                .createTime(game.getCreateTime())
                .updateTime(game.getUpdateTime())
                .status(game.getStatus())
                .drawProposerColor(game.getDrawProposerColor())
                .build();
    }
}
