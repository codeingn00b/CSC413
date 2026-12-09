package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FenTest {

    @Test
    void loadsStartingPosition() {
        Game game = Fen.load(
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
        );

        assertEquals(Color.WHITE, game.sideToMove());
        assertEquals(CastlingRights.all(), game.castlingRights());
        assertNull(game.enPassantTarget());
    }

    @Test
    void loadsBlackToMoveAndNoCastlingRights() {
        Game game = Fen.load(
                "8/8/8/8/8/8/8/8 b - - 0 1"
        );

        assertEquals(Color.BLACK, game.sideToMove());
        assertEquals(CastlingRights.none(), game.castlingRights());
        assertNull(game.enPassantTarget());
    }

    @Test
    void loadsEnPassantTarget() {
        Game game = Fen.load(
                "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2"
        );

        assertEquals(new Position(4, 5), game.enPassantTarget());
    }

    @Test
    void rejectsNullFen() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load(null));
    }

    @Test
    void rejectsFenWithWrongNumberOfFields() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - -"));
    }

    @Test
    void rejectsInvalidActiveColor() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 x - - 0 1"));
    }

    @Test
    void rejectsInvalidEnPassantSquare() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - z9 0 1"));
    }

    @Test
    void rejectsInvalidEnPassantRankForSideToMove() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - e3 0 1"));
    }

    @Test
    void rejectsNegativeHalfmoveClock() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - - -1 1"));
    }

    @Test
    void rejectsZeroFullmoveNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load("8/8/8/8/8/8/8/8 w - - 0 0"));
    }

    @Test
    void rejectsDuplicateCastlingRights() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load(
                        "8/8/8/8/8/8/8/8 w KKQkq - 0 1"));
    }

    @Test
    void rejectsEnPassantWhenPreviousPawnDidNotMoveTwoSquares() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load(
                        "8/8/8/8/8/8/8/8 w - e6 0 1"));
    }

    @Test
    void rejectsOccupiedEnPassantTarget() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load(
                        "4k3/8/4P3/4p3/8/8/8/4K3 w - e6 0 1"));
    }

    @Test
    void rejectsEnPassantWithoutPawnOnDoubleStepDestination() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load(
                        "4k3/8/8/8/8/8/8/4K3 w - e6 0 1"));
    }

    @Test
    void rejectsInvalidHalfmoveClock() {
        assertThrows(IllegalArgumentException.class,
                () -> Fen.load(
                        "8/8/8/8/8/8/8/8 w - - abc 1"));
    }

    @Test
    void loadsHalfmoveClockAndInitializesDrawRules() {
        FiftyMoveRule rule = new FiftyMoveRule();

        Game game = Fen.load(
                "4k3/8/8/8/8/8/8/4K3 w - - 100 1",
                List.of(rule)
        );

        assertEquals(100, game.halfmoveClock());
        assertEquals(100, rule.halfmoveClock());
        assertEquals(
                java.util.Optional.of(FiftyMoveRule.CLAIM_REASON),
                game.claimableDrawReason()
        );
    }
}
