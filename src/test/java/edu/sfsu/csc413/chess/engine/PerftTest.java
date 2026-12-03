
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerftTest {

    @ParameterizedTest(name = "Perft depth {1} should produce {2} nodes")
    @CsvSource({
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 1, 20",
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 2, 400",
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 3, 8902",
            "'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1', 4, 197281",

            "'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1', 1, 48",
            "'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1', 2, 2039",
            "'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1', 3, 97862",

            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 1, 14",
            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 2, 191",
            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 3, 2812",
            "'8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1', 4, 43238"
    })
    void publishedPerftCounts(String fen, int depth, long expected) {
        String[] fields = fen.split("\\s+");

        Color sideToMove = fields[1].equals("w")
                ? Color.WHITE
                : Color.BLACK;

        // Temporary test setup: the existing BoardFactory parses piece placement.
        // Full FEN state will be tested through Fen.load() after implementation.
        Game game = new Game(BoardFactory.fromFen(fen), sideToMove);

        long actual = count(game, depth);

        assertEquals(expected, actual,
                "Incorrect node count at depth " + depth + " for FEN: " + fen);
    }

    // Temporary test-only Perft implementation.
    // This lets us establish the red test before changing production code.
    private static long count(Game game, int depth) {
        if (depth == 0) {
            return 1;
        }

        long nodes = 0;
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
