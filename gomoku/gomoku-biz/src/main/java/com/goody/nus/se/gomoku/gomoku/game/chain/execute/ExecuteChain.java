package com.goody.nus.se.gomoku.gomoku.game.chain.execute;

import com.goody.nus.se.gomoku.gomoku.enums.ActionType;
import com.goody.nus.se.gomoku.gomoku.model.GameAction;
import com.goody.nus.se.gomoku.gomoku.mongo.entity.GameDocument;

import java.util.List;

/**
 * execute chain interface
 *
 * @author Haotian
 * @version 1.0, 2025/10/14
 */
public interface ExecuteChain {

    /**
     * execute the action
     *
     * @param game   the game document
     * @param action the action to execute
     */
    boolean check(GameDocument game, GameAction action);

    /**
     * execute the action
     *
     * @param game   the game document
     * @param action the action to execute
     */
    void execute(GameDocument game, GameAction action);

    /**
     * get the action types
     *
     * @return the action types
     */
    List<ActionType> getActionTypes();

    /**
     * get the sort order
     *
     * @return the sort order
     */
    int sort();
}
