# Gomoku Game Logic Design Document

## 1. Overview

This document outlines the design for the Gomoku (Five-in-a-Row) game logic module using a polling-based architecture
with MongoDB for state persistence.

## 2. Architecture Principles

- **Polling-based**: Frontend polls game state periodically (no WebSocket)
- **Action + Snapshot Pattern**: Separate game actions from state snapshots
- **Chain of Responsibility**: Modular rule validation and game logic
- **Hybrid Storage**: Redis for active games (fast), MongoDB for history (persistent)
- **Stateless Backend**: Easy horizontal scaling

## 3. Data Models

### 3.1 GameDocument (MongoDB Collection)

```java

@Document(collection = "games")
class GameDocument {
    @Id
    private String roomId;                    // Primary key

    // Player information
    private Long blackPlayerId;
    private Long whitePlayerId;
    private Boolean blackReady;               // Black player ready status
    private Boolean whiteReady;               // White player ready status

    // Current state snapshot
    private GameStateSnapshot currentState;

    // Last action (for frontend diff detection)
    private GameAction lastAction;

    // Action history (for replay functionality)
    private List<GameAction> actionHistory;

    // Metadata
    private Long createTime;
    private Long updateTime;
    private GameStatus status;                // WAITING, PLAYING, FINISHED
}
```

### 3.2 GameStateSnapshot

```java
class GameStateSnapshot {
    private int[][] board;                    // 15x15 board: 0=empty, 1=black, 2=white
    private PlayerColor currentTurn;          // BLACK, WHITE
    private Integer winner;                   // null=ongoing, 1=black, 2=white, 0=draw
    private Integer totalMoves;               // Total number of moves
    private Long version;                     // For version tracking and optimistic locking
    private Long snapshotTime;                // Timestamp of this snapshot
}
```

### 3.3 GameAction

```java
class GameAction {
    private ActionType type;                  // Action type enum
    private Long playerId;                    // Player who performed the action
    private Position position;                // Stone position (nullable, only for MOVE)
    private PlayerColor color;                // Stone color (for frontend convenience)
    private Long timestamp;                   // Action timestamp (critical for history tracking)
}

enum ActionType {
    READY,                // Player marks ready (during WAITING phase)
    GAME_START,           // Game starts (system triggered when both ready)
    MOVE,                 // Player places stone
    SURRENDER,            // Player surrenders
    TIMEOUT               // Time runs out (system triggered)
}
```

**Design Notes**:

- `timestamp` is essential for action history ordering and timeout detection
- `color` is included to simplify frontend rendering (avoids playerId lookup)
- Timeout is detected by comparing `currentTime - lastAction.timestamp > threshold`
- `READY` action transitions from `WAITING` → `PLAYING` when both players ready

### 3.4 Supporting Models

```java
class Position {
    private int x;        // 0-14
    private int y;        // 0-14
}

enum PlayerColor {
    BLACK(1),
    WHITE(2);
    private final int value;
}

enum GameStatus {
    WAITING,              // Waiting for players
    PLAYING,              // Game in progress
    FINISHED              // Game ended (normal finish, surrender, or timeout)
}
```

## 4. API Design

### 4.1 Execute Action

**Endpoint**: `POST /api/game/{roomId}/action`

**Request Examples**:

Ready up:

```json
{
  "type": "READY"
}
```

Make a move:

```json
{
  "type": "MOVE",
  "position": {
    "x": 7,
    "y": 7
  }
}
```

Surrender:

```json
{
  "type": "SURRENDER"
}
```

**Response** (Success - READY action):

```json
{
  "currentState": {
    "board": [
      [
        0,
        0,
        ...
      ],
      ...
    ],
    "currentTurn": null,
    "winner": null,
    "totalMoves": 0,
    "version": 1,
    "snapshotTime": 1697123456789
  },
  "lastAction": {
    "type": "READY",
    "playerId": 1001,
    "position": null,
    "color": "BLACK",
    "timestamp": 1697123456789
  },
  "isMyTurn": false,
  "myColor": "BLACK",
  "blackReady": true,
  "whiteReady": false
}
```

**Response** (Success - MOVE action):

```json
{
  "currentState": {
    "board": [
      [
        0,
        0,
        ...
      ],
      ...
    ],
    "currentTurn": "WHITE",
    "winner": null,
    "totalMoves": 1,
    "version": 2,
    "snapshotTime": 1697123456789
  },
  "lastAction": {
    "type": "MOVE",
    "playerId": 1001,
    "position": {
      "x": 7,
      "y": 7
    },
    "color": "BLACK",
    "timestamp": 1697123456789
  },
  "isMyTurn": false,
  "myColor": "BLACK",
  "blackReady": true,
  "whiteReady": true
}
```

**Response** (Error):

```json
{
  "success": false,
  "message": "Invalid move",
  "currentState": {
    ...
  },
  "lastAction": {
    ...
  },
  "isMyTurn": true,
  "myColor": "BLACK"
}
```

**Design Note**: Both success and error responses return the same structure. Error responses include `success: false`and
`message` fields, but still provide current game state for frontend consistency.

### 4.2 Query Game State

**Endpoint**: `GET /api/game/{roomId}/state`

**Response**:

```json
{
  "currentState": {
    "board": [
      [
        0,
        0,
        ...
      ],
      ...
    ],
    "currentTurn": "WHITE",
    "winner": null,
    "totalMoves": 1,
    "version": 2,
    "snapshotTime": 1697123456789
  },
  "lastAction": {
    "type": "MOVE",
    "playerId": 1001,
    "position": {
      "x": 7,
      "y": 7
    },
    "color": "BLACK",
    "timestamp": 1697123456789
  },
  "isMyTurn": false,
  "myColor": "WHITE",
  "blackReady": true,
  "whiteReady": true
}
```

**Design Note**: This response structure is identical to the action endpoint response (success case). Frontend can use
the same parsing logic for both endpoints.

## 5. Chain of Responsibility Pattern

### 5.1 Handler Interface

```java
interface GameRuleHandler {
    /**
     * Process game logic
     * @param context Game context containing action and state
     * @return Handler result indicating whether to continue chain
     */
    HandlerResult handle(GameContext context);

    /**
     * Handler priority (lower value = higher priority)
     */
    int getPriority();
}
```

### 5.2 GameContext

```java
class GameContext {
    private GameAction action;
    private GameStateSnapshot currentState;
    private GameStateSnapshot newState;         // Modified by handlers
    private GameDocument gameDocument;
    private Map<String, Object> contextData;    // Shared data between handlers
    private List<String> validationErrors;
    private boolean shouldTerminate;            // Stop chain execution
}
```

### 5.3 HandlerResult

```java
class HandlerResult {
    private boolean shouldContinue;             // Continue to next handler
    private GameStatus gameStatus;              // Updated game status
    private String message;                     // Result message
    private Map<String, Object> data;           // Additional data
}
```

### 5.4 Chain Factory

```java

@Component
class GameRuleChainFactory {

    @Autowired
    private List<GameRuleHandler> allHandlers;

    public GameRuleChain createChain(ActionType actionType) {
        return switch (actionType) {
            case READY -> createReadyChain();
            case MOVE -> createMoveChain();
            case SURRENDER -> createSurrenderChain();
            case TIMEOUT -> createTimeoutChain();
            default -> throw new UnsupportedActionException(actionType);
        };
    }

    private GameRuleChain createReadyChain() {
        return new GameRuleChain(
                new GameStatusValidationHandler(),      // 1. Check game is WAITING
                new PlayerValidationHandler(),          // 2. Validate player belongs to game
                new ReadyStatusUpdateHandler(),         // 3. Update player ready status
                new BothReadyCheckHandler(),            // 4. If both ready, transition to PLAYING
                new GameStartHandler()                  // 5. Initialize board and set first turn
        );
    }

    private GameRuleChain createMoveChain() {
        return new GameRuleChain(
                new GameStatusValidationHandler(),      // 1. Check game is PLAYING
                new PlayerTurnValidationHandler(),      // 2. Check player's turn
                new MoveValidationHandler(),            // 3. Validate move position (bounds + empty)
                new BoardUpdateHandler(),               // 4. Update board state
                new WinConditionHandler(),              // 5. Check win condition (5-in-a-row)
                new DrawConditionHandler(),             // 6. Check draw (board full)
                new TurnSwitchHandler()                 // 7. Switch turn
        );
    }

    private GameRuleChain createSurrenderChain() {
        return new GameRuleChain(
                new GameStatusValidationHandler(),
                new PlayerValidationHandler(),
                new SurrenderHandler(),
                new GameEndHandler()
        );
    }

    private GameRuleChain createTimeoutChain() {
        return new GameRuleChain(
                new TimeoutValidationHandler(),
                new GameEndHandler()
        );
    }
}
```

### 5.5 Example Handlers

#### ReadyStatusUpdateHandler

```java

@Component
public class ReadyStatusUpdateHandler implements GameRuleHandler {

    @Override
    public HandlerResult handle(GameContext context) {
        GameDocument game = context.getGameDocument();
        Long playerId = context.getAction().getPlayerId();

        // Update ready status
        if (playerId.equals(game.getBlackPlayerId())) {
            game.setBlackReady(true);
        } else if (playerId.equals(game.getWhitePlayerId())) {
            game.setWhiteReady(true);
        }

        return HandlerResult.success();
    }

    @Override
    public int getPriority() {
        return 200;
    }
}
```

#### BothReadyCheckHandler

```java

@Component
public class BothReadyCheckHandler implements GameRuleHandler {

    @Override
    public HandlerResult handle(GameContext context) {
        GameDocument game = context.getGameDocument();

        // Check if both players are ready
        if (Boolean.TRUE.equals(game.getBlackReady()) &&
                Boolean.TRUE.equals(game.getWhiteReady())) {

            // Transition to PLAYING
            game.setStatus(GameStatus.PLAYING);

            // Store flag in context for next handler
            context.putContextData("shouldStartGame", true);
        }

        return HandlerResult.success();
    }

    @Override
    public int getPriority() {
        return 300;
    }
}
```

#### GameStartHandler

```java

@Component
public class GameStartHandler implements GameRuleHandler {

    @Override
    public HandlerResult handle(GameContext context) {
        // Only execute if both players ready
        if (!Boolean.TRUE.equals(context.getContextData("shouldStartGame"))) {
            return HandlerResult.success();
        }

        // Initialize board
        int[][] board = new int[15][15];

        GameStateSnapshot newState = context.getNewState();
        newState.setBoard(board);
        newState.setCurrentTurn(PlayerColor.BLACK);  // Black starts
        newState.setTotalMoves(0);
        newState.setWinner(null);

        // Create GAME_START action
        GameAction startAction = GameAction.builder()
                .type(ActionType.GAME_START)
                .playerId(null)  // System action
                .timestamp(System.currentTimeMillis())
                .build();

        context.getGameDocument().addActionToHistory(startAction);

        return HandlerResult.builder()
                .shouldContinue(true)
                .gameStatus(GameStatus.PLAYING)
                .message("Game started")
                .build();
    }

    @Override
    public int getPriority() {
        return 400;
    }
}
```

#### MoveValidationHandler

```java

@Component
public class MoveValidationHandler implements GameRuleHandler {

    @Override
    public HandlerResult handle(GameContext context) {
        Position pos = context.getAction().getPosition();
        int[][] board = context.getCurrentState().getBoard();

        // Validate position bounds
        if (pos.getX() < 0 || pos.getX() >= 15 ||
                pos.getY() < 0 || pos.getY() >= 15) {
            return HandlerResult.failure("Invalid position: out of bounds");
        }

        // Validate position is empty
        if (board[pos.getX()][pos.getY()] != 0) {
            return HandlerResult.failure("Invalid position: already occupied");
        }

        return HandlerResult.success();
    }

    @Override
    public int getPriority() {
        return 300;
    }
}
```

#### WinConditionHandler

```java

@Component
public class WinConditionHandler implements GameRuleHandler {

    @Override
    public HandlerResult handle(GameContext context) {
        Position lastMove = context.getAction().getPosition();
        int[][] board = context.getNewState().getBoard();
        int color = context.getAction().getColor().getValue();

        // Check 4 directions: horizontal, vertical, diagonal, anti-diagonal
        if (checkDirection(board, lastMove, color, 1, 0) ||   // Horizontal
                checkDirection(board, lastMove, color, 0, 1) ||   // Vertical
                checkDirection(board, lastMove, color, 1, 1) ||   // Diagonal
                checkDirection(board, lastMove, color, 1, -1)) {  // Anti-diagonal

            context.getNewState().setWinner(color);
            context.getNewState().setGameStatus(GameStatus.FINISHED);

            String winner = color == 1 ? "Black" : "White";
            return HandlerResult.builder()
                    .shouldContinue(false)  // Stop chain
                    .gameStatus(GameStatus.FINISHED)
                    .message(winner + " wins!")
                    .build();
        }

        return HandlerResult.success();
    }

    private boolean checkDirection(int[][] board, Position pos, int color,
                                   int dx, int dy) {
        int count = 1;  // Count the current stone

        // Count in positive direction
        count += countStones(board, pos, color, dx, dy);

        // Count in negative direction
        count += countStones(board, pos, color, -dx, -dy);

        return count >= 5;
    }

    private int countStones(int[][] board, Position pos, int color,
                            int dx, int dy) {
        int count = 0;
        int x = pos.getX() + dx;
        int y = pos.getY() + dy;

        while (x >= 0 && x < 15 && y >= 0 && y < 15 &&
                board[x][y] == color) {
            count++;
            x += dx;
            y += dy;
        }

        return count;
    }

    @Override
    public int getPriority() {
        return 500;
    }
}
```

## 6. Service Layer

### 6.1 GameService

```java

@Service
public class GameService {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameRuleChainFactory chainFactory;

    @Autowired
    private RedisLockService lockService;

    /**
     * Execute game action
     */
    public GameActionResult executeAction(String roomId, Long playerId,
                                          ActionRequest request) {
        // 1. Acquire distributed lock
        String lockKey = "game:lock:" + roomId;
        return lockService.executeWithLock(lockKey, 5000, () -> {

            // 2. Load game document
            GameDocument game = gameRepository.findByRoomId(roomId)
                    .orElseThrow(() -> new GameNotFoundException(roomId));

            // 3. Validate player belongs to game
            validatePlayer(game, playerId);

            // 4. Build action
            GameAction action = buildAction(request, playerId, game);

            // 5. Execute chain of responsibility
            GameRuleChain chain = chainFactory.createChain(action.getType());
            GameContext context = new GameContext(action, game.getCurrentState(), game);
            GameResult result = chain.execute(context);

            // 6. Check result
            if (!result.isSuccess()) {
                throw new GameActionException(result.getMessage());
            }

            // 7. Update document
            game.setLastAction(action);
            game.setCurrentState(result.getNewState());
            game.addActionToHistory(action);
            game.setUpdateTime(System.currentTimeMillis());
            game.setStatus(result.getGameStatus());

            // 8. Save to MongoDB
            gameRepository.save(game);

            // 9. Return result
            return GameActionResult.builder()
                    .success(true)
                    .message(result.getMessage())
                    .currentState(game.getCurrentState())
                    .lastAction(action)
                    .build();
        });
    }

    /**
     * Query game state
     */
    public GameStateResponse getState(String roomId, Long playerId) {
        GameDocument game = gameRepository.findByRoomId(roomId)
                .orElseThrow(() -> new GameNotFoundException(roomId));

        validatePlayer(game, playerId);

        boolean isMyTurn = isPlayerTurn(game, playerId);
        PlayerColor myColor = getPlayerColor(game, playerId);

        return GameStateResponse.builder()
                .currentState(game.getCurrentState())
                .lastAction(game.getLastAction())
                .isMyTurn(isMyTurn)
                .myColor(myColor)
                .opponentInfo(getOpponentInfo(game, playerId))
                .build();
    }

    private GameAction buildAction(ActionRequest request, Long playerId,
                                   GameDocument game) {
        return GameAction.builder()
                .actionId(generateActionId())
                .type(request.getType())
                .playerId(playerId)
                .position(request.getPosition())
                .color(getPlayerColor(game, playerId))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    private boolean isPlayerTurn(GameDocument game, Long playerId) {
        PlayerColor currentTurn = game.getCurrentState().getCurrentTurn();
        PlayerColor playerColor = getPlayerColor(game, playerId);
        return currentTurn == playerColor;
    }

    private PlayerColor getPlayerColor(GameDocument game, Long playerId) {
        if (playerId.equals(game.getBlackPlayerId())) {
            return PlayerColor.BLACK;
        } else if (playerId.equals(game.getWhitePlayerId())) {
            return PlayerColor.WHITE;
        }
        throw new PlayerNotInGameException(playerId, game.getRoomId());
    }
}
```

## 7. Storage Architecture

### 7.1 Hybrid Storage Strategy

**Redis (Active Games)**:

- Store all games with status `PLAYING`
- Key pattern: `game:state:{roomId}`
- TTL: 30 minutes (auto-cleanup inactive games)
- All read/write operations during gameplay hit Redis

**MongoDB (Persistent Storage)**:

- Store completed games for history/analytics
- Triggered when game status becomes `FINISHED`
- Used for: replay, statistics, ranking calculations

**Performance Comparison**:

- Redis operations: < 1ms
- MongoDB operations: 5-50ms

### 7.2 Data Flow

```
Game Start → Create in Redis (TTL 30min)
   ↓
Active Gameplay → All operations on Redis
   ↓
Game End → Async write to MongoDB → Delete from Redis (or let TTL expire)
   ↓
History Query → Read from MongoDB
```

## 8. Database Schema

### 8.1 MongoDB Indexes

```javascript
// Composite index for queries
db.games.createIndex({"roomId": 1}, {unique: true});
db.games.createIndex({"status": 1, "updateTime": -1});
db.games.createIndex({"blackPlayerId": 1});
db.games.createIndex({"whitePlayerId": 1});

// TTL index for auto-cleanup (delete after 7 days)
db.games.createIndex({"updateTime": 1}, {expireAfterSeconds: 604800});
```

## 9. Concurrency Control

### 9.1 Distributed Lock (Redis)

```java

@Service
public class RedisLockService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public <T> T executeWithLock(String lockKey, long timeout,
                                 Supplier<T> action) {
        String lockValue = UUID.randomUUID().toString();
        boolean acquired = false;

        try {
            // Try to acquire lock
            acquired = redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, lockValue, timeout, TimeUnit.MILLISECONDS);

            if (!acquired) {
                throw new ConcurrentActionException("Another action is in progress");
            }

            // Execute action
            return action.get();

        } finally {
            // Release lock
            if (acquired) {
                releaseLock(lockKey, lockValue);
            }
        }
    }

    private void releaseLock(String lockKey, String lockValue) {
        // Lua script to ensure atomic check-and-delete
        String script =
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                        "    return redis.call('del', KEYS[1]) " +
                        "else " +
                        "    return 0 " +
                        "end";

        redisTemplate.execute(
                RedisScript.of(script, Long.class),
                Collections.singletonList(lockKey),
                lockValue
        );
    }
}
```

### 9.2 Optimistic Locking (MongoDB)

```java

@Service
public class GameRepository {

    @Autowired
    private MongoTemplate mongoTemplate;

    public void save(GameDocument game) {
        Query query = Query.query(
                Criteria.where("roomId").is(game.getRoomId())
                        .and("currentState.version").is(game.getCurrentState().getVersion())
        );

        // Increment version
        game.getCurrentState().setVersion(
                game.getCurrentState().getVersion() + 1
        );

        Update update = new Update()
                .set("currentState", game.getCurrentState())
                .set("lastAction", game.getLastAction())
                .set("updateTime", game.getUpdateTime())
                .push("actionHistory", game.getLastAction());

        UpdateResult result = mongoTemplate.updateFirst(query, update, GameDocument.class);

        if (result.getModifiedCount() == 0) {
            throw new OptimisticLockException("Game state has been modified by another request");
        }
    }
}
```

## 10. Error Handling

### 10.1 Exception Hierarchy

```java
// Base exception
class GameException extends RuntimeException {
    private String errorCode;
    private Map<String, Object> details;
}

// Specific exceptions
class GameNotFoundException extends GameException {
}

class PlayerNotInGameException extends GameException {
}

class InvalidMoveException extends GameException {
}

class NotYourTurnException extends GameException {
}

class GameAlreadyFinishedException extends GameException {
}

class ConcurrentActionException extends GameException {
}

class OptimisticLockException extends GameException {
}
```

### 10.2 Global Exception Handler

```java

@RestControllerAdvice
public class GameExceptionHandler {

    @ExceptionHandler(GameException.class)
    public ResponseEntity<ErrorResponse> handleGameException(GameException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.builder()
                        .success(false)
                        .errorCode(e.getErrorCode())
                        .message(e.getMessage())
                        .details(e.getDetails())
                        .timestamp(System.currentTimeMillis())
                        .build());
    }
}
```

## 11. Testing Strategy

### 11.1 Unit Tests

```java

@SpringBootTest
class WinConditionHandlerTest {

    @Autowired
    private WinConditionHandler handler;

    @Test
    void testHorizontalWin() {
        // Arrange
        int[][] board = createEmptyBoard();
        // Place 5 black stones horizontally at row 7
        for (int i = 0; i < 5; i++) {
            board[7][i] = 1;
        }

        GameContext context = createContext(board, new Position(7, 4), PlayerColor.BLACK);

        // Act
        HandlerResult result = handler.handle(context);

        // Assert
        assertFalse(result.isShouldContinue());
        assertEquals(GameStatus.FINISHED, result.getGameStatus());
        assertEquals(1, context.getNewState().getWinner());
    }

    @Test
    void testNoWinWithOnlyFourStones() {
        // Similar test for non-winning condition
    }
}
```

### 11.2 Integration Tests

```java

@SpringBootTest
@AutoConfigureMockMvc
class GameIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameRepository gameRepository;

    @Test
    void testCompleteGameFlow() throws Exception {
        // 1. Create game
        String roomId = "test-room-001";
        createTestGame(roomId, 1001L, 1002L);

        // 2. Player 1 makes first move
        mockMvc.perform(post("/api/game/{roomId}/action", roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"MOVE\",\"position\":{\"x\":7,\"y\":7}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 3. Query state
        mockMvc.perform(get("/api/game/{roomId}/state", roomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentState.totalMoves").value(1))
                .andExpect(jsonPath("$.currentState.currentTurn").value("WHITE"));

        // 4. Player 2 tries to move at same position (should fail)
        mockMvc.perform(post("/api/game/{roomId}/action", roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"MOVE\",\"position\":{\"x\":7,\"y\":7}}"))
                .andExpect(status().isBadRequest());
    }
}
```

## 12. Performance Considerations

### 12.1 Caching Strategy

```java

@Service
public class GameCacheService {

    @Autowired
    private RedisTemplate<String, GameDocument> redisTemplate;

    @Autowired
    private GameRepository gameRepository;

    private static final String CACHE_PREFIX = "game:state:";
    private static final long CACHE_TTL = 10 * 60; // 10 minutes

    public GameDocument getGame(String roomId) {
        String cacheKey = CACHE_PREFIX + roomId;

        // Try cache first
        GameDocument cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // Load from MongoDB
        GameDocument game = gameRepository.findByRoomId(roomId)
                .orElseThrow(() -> new GameNotFoundException(roomId));

        // Cache it
        redisTemplate.opsForValue().set(cacheKey, game, CACHE_TTL, TimeUnit.SECONDS);

        return game;
    }

    public void invalidateCache(String roomId) {
        redisTemplate.delete(CACHE_PREFIX + roomId);
    }
}
```

### 12.2 Optimization Tips

1. **Board Representation**: Use `byte[][]` instead of `int[][]` to reduce memory
2. **Action History**: Consider separate collection for history if it grows large
3. **Polling Optimization**: Return HTTP 304 (Not Modified) if no changes
4. **Index Strategy**: Compound index on `(status, updateTime)` for cleanup queries
5. **Connection Pooling**: Configure MongoDB connection pool size appropriately

## 13. Game Flow

### 13.1 Complete Game Lifecycle

```
1. Matching Complete → Room Created
   ↓
2. Game Document Created (status: WAITING, blackReady: false, whiteReady: false)
   ↓
3. Both players enter room and poll /state endpoint
   ↓
4. Player 1 sends READY action → blackReady: true
   ↓
5. Player 2 sends READY action → whiteReady: true
   ↓
6. System automatically triggers GAME_START → status: PLAYING, currentTurn: BLACK
   ↓
7. Players take turns sending MOVE actions
   ↓
8. Game ends (5-in-a-row / surrender / timeout) → status: FINISHED
   ↓
9. Game document written to MongoDB, removed from Redis
```

### 13.2 Ready Phase Details

**When room is created**:

- `status = WAITING`
- `blackReady = false`
- `whiteReady = false`
- `currentState.currentTurn = null`
- `currentState.board = null`

**After first player ready**:

- One player's ready status becomes `true`
- Game remains in `WAITING` status
- Frontend should show "Waiting for opponent..."

**After both players ready**:

- Both ready statuses become `true`
- `status` transitions to `PLAYING`
- `GAME_START` action is automatically added to history
- Board is initialized (empty 15x15)
- `currentTurn` is set to `BLACK`
- Game begins immediately

### 13.3 Timeout Detection

**Timeout Mechanism**:

```java
// Scheduled task runs every 5 seconds
@Scheduled(fixedRate = 5000)
public void checkTimeouts() {
    List<GameDocument> activeGames = gameRepository.findByStatus(GameStatus.PLAYING);

    for (GameDocument game : activeGames) {
        long timeSinceLastAction = System.currentTimeMillis() - game.getLastAction().getTimestamp();

        if (timeSinceLastAction > MOVE_TIMEOUT_MS) {  // e.g., 30 seconds
            // Create TIMEOUT action
            PlayerColor currentTurn = game.getCurrentState().getCurrentTurn();
            Long timeoutPlayerId = getPlayerIdByColor(game, currentTurn);

            executeAction(game.getRoomId(), timeoutPlayerId,
                    new ActionRequest(ActionType.TIMEOUT));
        }
    }
}
```

## 14. Future Enhancements

1. **Replay System**: Use `actionHistory` to replay games
2. **Spectator Mode**: Allow observers to poll game state
3. **AI Opponent**: Integrate AI engine as virtual player
4. **Undo/Redo**: Add `UNDO_REQUEST` and `UNDO_ACCEPT` action types
5. **Chat System**: Add chat messages to action types
6. **Tournament Mode**: Track multiple games in tournament bracket
7. **Analytics**: Store game statistics for ranking calculations
8. **Cancel Ready**: Allow players to cancel ready status before game starts

---

**Document Version**: 1.1
**Last Updated**: 2025-10-13
**Author**: Development Team
