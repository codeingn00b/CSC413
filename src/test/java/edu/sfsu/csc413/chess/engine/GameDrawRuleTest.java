package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class GameDrawRuleTest {

    private static class TestDrawRule implements DrawRule {
        private final AtomicInteger resetCount = new AtomicInteger();
        private final AtomicInteger moveCount = new AtomicInteger();
        private final AtomicInteger undoCount = new AtomicInteger();

        @Override
        public void reset(Game game) {
            resetCount.incrementAndGet();
        }

        @Override
        public void onMove(Game game, Move move) {
            moveCount.incrementAndGet();
        }

        @Override
        public void undo() {
            undoCount.incrementAndGet();
        }

        @Override
        public Optional<String> claimableDrawReason() {
            return Optional.of("Test draw condition");
        }
    }

    @Test
    void constructorResetsInjectedDrawRules() {
        TestDrawRule rule = new TestDrawRule();

        new Game(
                BoardFactory.standard(),
                Color.WHITE,
                CastlingRights.none(),
                null,
                List.of(rule)
        );

        assertEquals(1, rule.resetCount.get());
    }

    @Test
    void claimableDrawReasonReturnsFirstAvailableReason() {
        TestDrawRule rule = new TestDrawRule();

        Game game = new Game(
                BoardFactory.standard(),
                Color.WHITE,
                CastlingRights.none(),
                null,
                List.of(rule)
        );

        assertEquals(
                Optional.of("Test draw condition"),
                game.claimableDrawReason()
        );
    }

    @Test
    void successfulMoveNotifiesDrawRules() {
        TestDrawRule rule = new TestDrawRule();

        Game game = new Game(
                BoardFactory.standard(),
                Color.WHITE,
                CastlingRights.none(),
                null,
                List.of(rule)
        );

        Move move = game.findLegalMove("e2e4").orElseThrow();

        game.play(move);

        assertEquals(1, rule.moveCount.get());
    }

    @Test
    void undoNotifiesDrawRules() {
        TestDrawRule rule = new TestDrawRule();

        Game game = new Game(
                BoardFactory.standard(),
                Color.WHITE,
                CastlingRights.none(),
                null,
                List.of(rule)
        );

        Move move = game.findLegalMove("e2e4").orElseThrow();

        game.play(move);
        game.undoLastMove();

        assertEquals(1, rule.undoCount.get());
    }
}
