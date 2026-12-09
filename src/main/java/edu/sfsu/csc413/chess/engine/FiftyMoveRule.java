package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Pawn;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Detects when one hundred half-moves have passed without a pawn move or
 * capture, making a draw claim available under the fifty-move rule.
 */
public final class FiftyMoveRule implements DrawRule {

    public static final int CLAIM_THRESHOLD = 100;

    public static final String CLAIM_REASON = "Fifty-move rule";

    private final Deque<Integer> previousClocks = new ArrayDeque<>();

    private int halfmoveClock;

    /**
     * Rebuilds the clock and undo history from the game's move history.
     */
    @Override
    public void reset(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }

        previousClocks.clear();

        if (game.history().isEmpty()) {
            halfmoveClock = game.halfmoveClock();
            return;
        }

        halfmoveClock = 0;

        for (Move move : game.history()) {
            previousClocks.push(halfmoveClock);
            halfmoveClock = resetsClock(move) ? 0 : halfmoveClock + 1;
        }
    }

    /** Records the old clock, then updates it for the completed move. */
    @Override
    public void onMove(Game game, Move move) {
        if (game == null || move == null) {
            throw new IllegalArgumentException("Game and move cannot be null");
        }

        previousClocks.push(halfmoveClock);
        halfmoveClock = resetsClock(move) ? 0 : halfmoveClock + 1;
    }

    /** Restores the clock saved by the most recent {@link #onMove} call. */
    @Override
    public void undo() {
        if (previousClocks.isEmpty()) {
            return;
        }
        halfmoveClock = previousClocks.pop();
    }

    @Override
    public Optional<String> claimableDrawReason() {
        return halfmoveClock >= CLAIM_THRESHOLD
                ? Optional.of(CLAIM_REASON)
                : Optional.empty();
    }

    /** Current number of half-moves since the last pawn move or capture. */
    public int halfmoveClock() {
        return halfmoveClock;
    }

    private static boolean resetsClock(Move move) {
        return move.moved() instanceof Pawn || move.isCapture();
    }
}
