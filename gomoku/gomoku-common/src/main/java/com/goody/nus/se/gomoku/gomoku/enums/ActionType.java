package com.goody.nus.se.gomoku.gomoku.enums;

/**
 * Game action types
 */
public enum ActionType {
    /**
     * Player marks ready (during WAITING phase)
     * When both players are ready, game automatically starts
     */
    READY,

    /**
     * Player places stone
     */
    MOVE,

    /**
     * Player surrenders
     */
    SURRENDER,

    /**
     * Player proposes a draw
     */
    DRAW,

    /**
     * Player agrees to the draw proposal
     */
    DRAW_AGREE,

    /**
     * Player disagrees with the draw proposal
     */
    DRAW_DISAGREE,

    /**
     * Player proposes to undo the last move
     */
    UNDO,

    /**
     * Player agrees to the undo proposal
     */
    UNDO_AGREE,

    /**
     * Player disagrees with the undo proposal
     */
    UNDO_DISAGREE,

    /**
     * Time runs out (system triggered)
     */
    TIMEOUT
}
