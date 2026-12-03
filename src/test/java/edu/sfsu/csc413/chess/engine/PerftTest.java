
package edu.sfsu.csc413.chess.engine;
import edu.sfsu.csc413.chess.model.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;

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
        Game game = Fen.load(fen);

        long actual = Perft.count(game, depth);

        assertEquals(expected, actual,
                "Incorrect node count at depth " + depth + " for FEN: " + fen);
    }

    @Test
    void perftRestoresEntireGameState() {
        Game game = Fen.load(
                "r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1"
        );

        // Save the original board.
        List<String> boardBefore = new ArrayList<>();

        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                boardBefore.add(
                        String.valueOf(
                                game.board().pieceAt(new Position(file, rank))
                        )
                );
            }
        }

        // Save all game metadata.
        Color sideBefore = game.sideToMove();
        CastlingRights rightsBefore = game.castlingRights();
        Position enPassantBefore = game.enPassantTarget();
        List<Move> historyBefore = game.history();

        // Run Perft.
        long nodes = Perft.count(game, 2);

        assertTrue(nodes > 0);

        // Check that the board is unchanged.
        List<String> boardAfter = new ArrayList<>();

        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                boardAfter.add(
                        String.valueOf(
                                game.board().pieceAt(new Position(file, rank))
                        )
                );
            }
        }

        assertEquals(boardBefore, boardAfter);

        // Check that all metadata is unchanged.
        assertEquals(sideBefore, game.sideToMove());
        assertEquals(rightsBefore, game.castlingRights());
        assertEquals(enPassantBefore, game.enPassantTarget());
        assertEquals(historyBefore, game.history());
    }


}
