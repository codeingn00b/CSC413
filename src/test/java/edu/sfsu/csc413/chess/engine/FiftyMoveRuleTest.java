package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Pawn;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Rook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FiftyMoveRuleTest {

    private FiftyMoveRule rule;
    private Game game;

    @BeforeEach
    void setUp() {
        rule = new FiftyMoveRule();
        game = new Game();
        rule.reset(game);
    }

    @Test
    void becomesClaimableOnHundredthHalfMove() {
        repeatQuietMoves(99);

        assertEquals(99, rule.halfmoveClock());
        assertTrue(rule.claimableDrawReason().isEmpty());

        rule.onMove(game, quietRookMove());

        assertEquals(100, rule.halfmoveClock());
        assertEquals(
                Optional.of(FiftyMoveRule.CLAIM_REASON),
                rule.claimableDrawReason());
    }

    @Test
    void pawnMoveResetsClock() {
        repeatQuietMoves(99);

        rule.onMove(game, Move.quiet(
                Position.parse("e2"),
                Position.parse("e3"),
                new Pawn(Color.WHITE)));

        assertEquals(0, rule.halfmoveClock());
        assertTrue(rule.claimableDrawReason().isEmpty());
    }

    @Test
    void captureResetsClock() {
        repeatQuietMoves(99);

        rule.onMove(game, Move.capture(
                Position.parse("a1"),
                Position.parse("a8"),
                new Rook(Color.WHITE),
                new Rook(Color.BLACK)));

        assertEquals(0, rule.halfmoveClock());
        assertTrue(rule.claimableDrawReason().isEmpty());
    }

    @Test
    void undoRestoresClockAndClaim() {
        repeatQuietMoves(100);
        rule.onMove(game, Move.quiet(
                Position.parse("e2"),
                Position.parse("e3"),
                new Pawn(Color.WHITE)));

        assertEquals(0, rule.halfmoveClock());

        rule.undo();

        assertEquals(100, rule.halfmoveClock());
        assertEquals(
                Optional.of(FiftyMoveRule.CLAIM_REASON),
                rule.claimableDrawReason());
    }

    @Test
    void resetRebuildsClockFromExistingGameHistory() {
        play("g1f3", "g8f6", "f3g1", "f6g8");

        rule.reset(game);

        assertEquals(4, rule.halfmoveClock());
    }

    @Test
    void resetStopsCountingAtMostRecentPawnMove() {
        play("g1f3", "g8f6", "e2e4", "f6g8");

        rule.reset(game);

        assertEquals(1, rule.halfmoveClock());
    }

    @Test
    void undoWorksAfterResettingFromExistingHistory() {
        play("g1f3", "g8f6", "f3g1", "f6g8");
        rule.reset(game);

        game.undoLastMove();
        rule.undo();

        assertEquals(3, rule.halfmoveClock());
    }

    private void repeatQuietMoves(int count) {
        for (int moveNumber = 0; moveNumber < count; moveNumber++) {
            rule.onMove(game, quietRookMove());
        }
    }

    private Move quietRookMove() {
        return Move.quiet(
                Position.parse("a1"),
                Position.parse("a2"),
                new Rook(Color.WHITE));
    }

    private void play(String... moves) {
        for (String notation : moves) {
            game.play(game.findLegalMove(notation).orElseThrow());
        }
    }
}
