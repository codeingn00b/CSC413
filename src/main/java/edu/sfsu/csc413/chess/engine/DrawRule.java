
package edu.sfsu.csc413.chess.engine;

import java.util.Optional;

import edu.sfsu.csc413.chess.model.Move;

/**
 * Defines a strategy for detecting claimable draw conditions.
 *
 * A detected draw condition does not automatically end the game.
 * It only indicates that a player may claim a draw.
 */
public interface DrawRule {

    /**
     * Initializes this rule for a new game.
     *
     * @param game the game being initialized
     */
    void reset(Game game);

    /**
     * Updates this rule after a legal move has been applied.
     *
     * @param game the game after the move
     * @param move the move that was played
     */
    void onMove(Game game, Move move);

    /**
     * Reverses the most recent tracking update when a move is undone.
     */
    void undo();

    /**
     * Returns the reason a draw can currently be claimed.
     *
     * @return the draw reason, or Optional.empty() if no draw is claimable
     */
    Optional<String> claimableDrawReason();
}
