package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;
import java.util.Objects;

/**
 * Immutable position identity for repetition, not a full FEN or saved game.
 * Move counters and piece object identities do not affect equality.
 */
public record PositionKey(String placement, Color sideToMove,
                          CastlingRights castlingRights, Position enPassantTarget) {
    public PositionKey {
        Objects.requireNonNull(placement);
        Objects.requireNonNull(sideToMove);
        Objects.requireNonNull(castlingRights);
    }

    /**
     * Captures the position without retaining its mutable board.
     * Under FIDE 9.2.3 an en passant target matters only if a legal capture
     * exists, including the king-safety check. legalMoves restores its trials.
     */
    public static PositionKey from(Game game) {
        Objects.requireNonNull(game);
        Position target = null;
        if (game.enPassantTarget() != null) {
            for (Move move : game.legalMoves()) {
                if (move.isEnPassant()) {
                    target = game.enPassantTarget();
                    break;
                }
            }
        }
        return new PositionKey(game.board().toString(), game.sideToMove(),
                game.castlingRights(), target);
    }
}
