package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Counts occurrences along the current played line, including its initial
 * position. The integration owner calls reset once, onMove exactly once after
 * each successful play, and undo once per successful game undo.
 * Reports a claimable current position; it does not end the game or implement
 * claims based on a move the player intends to make (FIDE 9.2.1.1).
 */
public final class ThreefoldRepetitionRule implements DrawRule {
    public static final String REASON = "Threefold Repetition";

    private final Deque<PositionKey> positions = new ArrayDeque<>();
    private final Map<PositionKey, Integer> occurrences = new HashMap<>();

    @Override
    public void reset(Game game) {
        PositionKey initial = PositionKey.from(game);
        positions.clear();
        occurrences.clear();
        record(initial);
    }

    @Override
    public void onMove(Game game, Move move) {
        if (positions.isEmpty()) {
            throw new IllegalStateException("Call reset before tracking moves");
        }
        Objects.requireNonNull(move);
        record(PositionKey.from(game));
    }

    private void record(PositionKey key) {
        positions.push(key);
        occurrences.merge(key, 1, Integer::sum);
    }

    @Override
    public void undo() {
        // Keep the initial position, just as an empty Game history does.
        if (positions.size() <= 1) {
            return;
        }
        PositionKey removed = positions.pop();
        occurrences.computeIfPresent(removed,
                (key, count) -> count == 1 ? null : count - 1);
    }

    public int currentOccurrences() {
        return positions.isEmpty() ? 0 : occurrences.get(positions.peek());
    }

    @Override
    public Optional<String> claimableDrawReason() {
        return currentOccurrences() >= 3 ? Optional.of(REASON) : Optional.empty();
    }
}
