package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

import java.util.List;

/**
 * Loads a chess game from a Forsyth-Edwards Notation (FEN) string.
 */
public final class Fen {

    private Fen() {
    }

    /**
     * Loads a game from a complete six-field FEN string.
     *
     * @param fen the FEN position
     * @return a game initialized from the FEN
     */
    public static Game load(String fen) {
        return load(fen, List.of());
    }

    /**
     * Loads a game from a complete six-field FEN string
     * with the supplied draw rules.
     *
     * @param fen the FEN position
     * @param drawRules the draw rules to apply to the game
     * @return a game initialized from the FEN
     */
    public static Game load(String fen, List<DrawRule> drawRules) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN cannot be null or blank");
        }

        String[] fields = fen.trim().split("\\s+");

        if (fields.length != 6) {
            throw new IllegalArgumentException(
                    "FEN must contain exactly six fields");
        }

        // Field 1: piece placement.
        var board = BoardFactory.fromFen(fields[0]);

        // Field 2: side to move.
        Color sideToMove;
        if (fields[1].equals("w")) {
            sideToMove = Color.WHITE;
        } else if (fields[1].equals("b")) {
            sideToMove = Color.BLACK;
        } else {
            throw new IllegalArgumentException(
                    "Invalid FEN active-color field: " + fields[1]);
        }

        // Field 3: castling availability.
        CastlingRights castlingRights =
                CastlingRights.fromFen(fields[2]);

        // Field 4: en passant target square.
        Position enPassantTarget =
                parseEnPassant(fields[3], sideToMove, board);

        // Field 5: halfmove clock.
        int halfmoveClock = parseNonNegative(fields[4], "halfmove clock");

        // Field 6: fullmove number.
        int fullmoveNumber = parseNonNegative(fields[5], "fullmove number");

        if (fullmoveNumber < 1) {
            throw new IllegalArgumentException(
                    "FEN fullmove number must be at least 1");
        }

        // Preserve the FEN halfmove clock for the fifty-move rule.
        // The fullmove number is validated but is not stored by Game.
        return new Game(
                board,
                sideToMove,
                castlingRights,
                enPassantTarget,
                halfmoveClock,
                drawRules
        );
    }

    private static Position parseEnPassant(
            String field, Color sideToMove,
            edu.sfsu.csc413.chess.model.Board board) {

        if (field.equals("-")) {
            return null;
        }

        if (field.length() != 2
                || field.charAt(0) < 'a'
                || field.charAt(0) > 'h'
                || (field.charAt(1) != '3' && field.charAt(1) != '6')) {
            throw new IllegalArgumentException(
                    "Invalid FEN en passant square: " + field);
        }

        int file = field.charAt(0) - 'a';
        int rank = field.charAt(1) - '1';

        int expectedRank = sideToMove == Color.WHITE ? 5 : 2;

        if (rank != expectedRank) {
            throw new IllegalArgumentException(
                    "En passant square is inconsistent with side to move");
        }

        Position target = new Position(file, rank);

        if (!board.isEmpty(target)) {
            throw new IllegalArgumentException(
                    "FEN en passant target square must be empty");
        }

        int pawnRank = sideToMove == Color.WHITE ? rank - 1 : rank + 1;
        int startRank = sideToMove == Color.WHITE ? rank + 1 : rank - 1;

        Position pawnSquare = new Position(file, pawnRank);
        Position startSquare = new Position(file, startRank);

        var expectedPawn = sideToMove == Color.WHITE
                ? edu.sfsu.csc413.chess.model.Color.BLACK
                : edu.sfsu.csc413.chess.model.Color.WHITE;

        var pawn = board.pieceAt(pawnSquare);

        if (pawn == null
                || pawn.type() != edu.sfsu.csc413.chess.model.PieceType.PAWN
                || pawn.color() != expectedPawn
                || !board.isEmpty(startSquare)) {
            throw new IllegalArgumentException(
                    "FEN en passant square has no valid preceding pawn double-step");
        }

        return target;
    }

    private static int parseNonNegative(String field, String name) {
        try {
            int value = Integer.parseInt(field);

            if (value < 0) {
                throw new IllegalArgumentException(
                        "FEN " + name + " cannot be negative");
            }

            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid FEN " + name + ": " + field,
                    exception);
        }
    }
}
