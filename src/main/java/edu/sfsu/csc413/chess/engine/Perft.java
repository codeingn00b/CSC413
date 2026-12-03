
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;

/**
 * Counts the number of leaf nodes reachable from a game position.
 */
public final class Perft {

    private Perft() {
    }

    /**
     * Counts the legal move tree to the specified depth.
     *
     * @param game the game position to examine
     * @param depth the search depth
     * @return the number of leaf nodes
     */
    public static long count(Game game, int depth) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }

        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }

        if (depth == 0) {
            return 1;
        }

        long nodes = 0;

        // Copy the moves because the game position changes during traversal.
        List<Move> moves = List.copyOf(game.legalMoves());

        for (Move move : moves) {
            game.play(move);
            try {
                nodes += count(game, depth - 1);
            } finally {
                game.undoLastMove();
            }
        }

        return nodes;
    }
}
