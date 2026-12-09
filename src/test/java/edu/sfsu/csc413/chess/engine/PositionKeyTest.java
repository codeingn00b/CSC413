package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PositionKeyTest {
    private PositionKey key(String fen) {
        return PositionKey.from(Fen.load(fen));
    }

    @Test
    void ignoresCountersAndPieceObjectIdentityButNotSideOrPlacement() {
        String board = "4k3/8/8/8/8/8/8/R3K2R";
        assertEquals(key(board + " w KQ - 0 1"), key(board + " w KQ - 99 80"));
        assertNotEquals(key(board + " w KQ - 0 1"), key(board + " b KQ - 0 1"));
        assertNotEquals(key(board + " w KQ - 0 1"),
                key("4k3/8/8/8/8/8/8/R2K3R w - - 0 1"));
        assertNotEquals(key("4k3/8/8/8/8/8/8/R3K3 w - - 0 1"),
                key("4k3/8/8/8/8/8/8/r3K3 w - - 0 1"));
        assertNotEquals(key("4k3/8/8/8/8/8/8/R3K3 w - - 0 1"),
                key("4k3/8/8/8/8/8/8/Q3K3 w - - 0 1"));
    }

    @Test
    void castlingRightsMatterEvenWhenPathIsBlocked() {
        String board = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";
        assertNotEquals(key(board + " w KQkq - 0 1"), key(board + " w Qkq - 0 1"));
        assertNotEquals(key(board + " w KQkq - 0 1"), key(board + " w Kkq - 0 1"));
        assertNotEquals(key(board + " w KQkq - 0 1"), key(board + " w KQq - 0 1"));
        assertNotEquals(key(board + " w KQkq - 0 1"), key(board + " w KQk - 0 1"));
    }

    @Test
    void legalEnPassantChangesIdentityForEitherColor() {
        String white = "4k3/8/8/3pP3/8/8/8/4K3 w - ";
        assertNotEquals(key(white + "d6 0 1"), key(white + "- 0 1"));
        String black = "4k3/8/8/8/3Pp3/8/8/4K3 b - ";
        assertNotEquals(key(black + "d3 0 1"), key(black + "- 0 1"));
    }

    @Test
    void unusableOrPinnedEnPassantTargetDoesNotChangeIdentity() {
        String noCapturer = "4k3/8/8/3p4/8/8/8/4K3 w - ";
        assertEquals(key(noCapturer + "d6 0 1"), key(noCapturer + "- 0 1"));
        String rankPin = "4k3/8/8/r4pPK/8/8/8/8 w - ";
        assertEquals(key(rankPin + "f6 0 1"), key(rankPin + "- 0 1"));
    }

    @Test
    void snapshotIsImmutableAndKeyLookupRestoresAllBoardObjects() {
        Game game = Fen.load("r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 1");
        Object[] pieces = new Object[64];
        for (int i = 0; i < 64; i++) {
            pieces[i] = game.board().pieceAt(new Position(i % 8, i / 8));
        }
        var rights = game.castlingRights();
        var target = game.enPassantTarget();
        PositionKey before = PositionKey.from(game);
        for (int i = 0; i < 64; i++) {
            assertSame(pieces[i], game.board().pieceAt(new Position(i % 8, i / 8)));
        }
        assertSame(rights, game.castlingRights());
        assertEquals(target, game.enPassantTarget());
        assertTrue(game.history().isEmpty());
        game.play(game.findLegalMove("e5d6").orElseThrow());
        assertNotEquals(before, PositionKey.from(game));
        game.undoLastMove();
        assertEquals(before, PositionKey.from(game));
    }
}
