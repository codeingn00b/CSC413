package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThreefoldRepetitionRuleTest {
    private static final String[] CYCLE = {"g1f3", "g8f6", "f3g1", "f6g8"};

    private void play(Game game, DrawRule rule, String... notations) {
        for (String notation : notations) {
            Move move = game.findLegalMove(notation).orElseThrow();
            game.play(move);
            rule.onMove(game, move);
        }
    }

    @Test
    void thirdOccurrenceIncludesInitialPositionAndDoesNotEndGame() {
        Game game = new Game();
        ThreefoldRepetitionRule rule = new ThreefoldRepetitionRule();
        rule.reset(game);
        assertEquals(1, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isEmpty());
        play(game, rule, CYCLE);
        assertEquals(2, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isEmpty());
        play(game, rule, CYCLE);
        assertEquals(3, rule.currentOccurrences());
        assertEquals(ThreefoldRepetitionRule.REASON, rule.claimableDrawReason().orElseThrow());
        assertFalse(game.isGameOver());
    }

    @Test
    void undoRemovesFutureCountsAndAnotherBranchDoesNotInheritThem() {
        Game game = new Game();
        ThreefoldRepetitionRule rule = new ThreefoldRepetitionRule();
        rule.reset(game);
        play(game, rule, CYCLE);
        play(game, rule, CYCLE);
        for (int i = 0; i < 4; i++) {
            game.undoLastMove().orElseThrow();
            rule.undo();
        }
        assertEquals(2, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isEmpty());
        play(game, rule, "b1c3", "b8c6", "c3b1", "c6b8");
        assertEquals(3, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isPresent());
    }

    @Test
    void resetStartsNewHistoryEvenForPreviouslySeenPosition() {
        Game game = new Game();
        ThreefoldRepetitionRule rule = new ThreefoldRepetitionRule();
        rule.reset(game);
        play(game, rule, CYCLE);
        play(game, rule, CYCLE);
        rule.reset(game);
        rule.undo();
        assertEquals(1, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isEmpty());
    }

    @Test
    void uninitializedRuleIsEmptyAndRequiresResetBeforeMoves() {
        ThreefoldRepetitionRule rule = new ThreefoldRepetitionRule();
        Game game = new Game();
        rule.undo();
        assertEquals(0, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isEmpty());
        assertThrows(IllegalStateException.class,
                () -> rule.onMove(game, game.findLegalMove("e2e4").orElseThrow()));
    }

    @Test
    void claimAppliesToCurrentPositionRatherThanAnyEarlierPosition() {
        Game game = new Game();
        ThreefoldRepetitionRule rule = new ThreefoldRepetitionRule();
        rule.reset(game);
        play(game, rule, CYCLE);
        play(game, rule, CYCLE);
        assertTrue(rule.claimableDrawReason().isPresent());
        play(game, rule, "e2e4");
        assertEquals(1, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isEmpty());
        game.undoLastMove().orElseThrow();
        rule.undo();
        assertEquals(3, rule.currentOccurrences());
        assertTrue(rule.claimableDrawReason().isPresent());
    }

    @Test
    void expiredUnusableEnPassantTargetStillCountsAsSamePosition() {
        Game game = Fen.load("4k1n1/8/8/3p4/8/8/8/4K1N1 w - d6 0 1");
        ThreefoldRepetitionRule rule = new ThreefoldRepetitionRule();
        rule.reset(game);
        play(game, rule, CYCLE);
        assertEquals(2, rule.currentOccurrences());
        play(game, rule, CYCLE);
        assertTrue(rule.claimableDrawReason().isPresent());
    }

    @Test
    void perftAndIllegalMoveDoNotPolluteTrackedHistory() {
        Game game = new Game();
        ThreefoldRepetitionRule rule = new ThreefoldRepetitionRule();
        rule.reset(game);
        play(game, rule, CYCLE);
        PositionKey before = PositionKey.from(game);
        assertEquals(8902, Perft.count(game, 3));
        assertEquals(before, PositionKey.from(game));
        assertEquals(2, rule.currentOccurrences());
        assertTrue(game.findLegalMove("e2e5").isEmpty());
        assertEquals(2, rule.currentOccurrences());
    }
}
