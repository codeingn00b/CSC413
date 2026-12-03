package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/**
 * Tracks the four castling rights independently of the board.
 *
 * A right is lost permanently when its king moves, or when its rook
 * moves from or is captured on its original square.
 */
public record CastlingRights(
        boolean whiteKingSide,
        boolean whiteQueenSide,
        boolean blackKingSide,
        boolean blackQueenSide) {

    public static CastlingRights none() {
        return new CastlingRights(false, false, false, false);
    }

    public static CastlingRights all() {
        return new CastlingRights(true, true, true, true);
    }

    public boolean canCastle(Color color, boolean kingSide) {
        if (color == Color.WHITE) {
            return kingSide ? whiteKingSide : whiteQueenSide;
        }

        return kingSide ? blackKingSide : blackQueenSide;
    }

    /**
     * Removes both castling rights belonging to the specified king.
     */
    public CastlingRights withoutKing(Color color) {
        if (color == Color.WHITE) {
            return new CastlingRights(
                    false, false, blackKingSide, blackQueenSide);
        }

        return new CastlingRights(
                whiteKingSide, whiteQueenSide, false, false);
    }

    /**
     * Removes the right associated with a rook's original square.
     * This also handles capturing a rook on that square.
     */
    public CastlingRights withoutRookAt(Position square) {
        if (square.equals(new Position(7, 0))) {
            return new CastlingRights(
                    false, whiteQueenSide,
                    blackKingSide, blackQueenSide);
        }

        if (square.equals(new Position(0, 0))) {
            return new CastlingRights(
                    whiteKingSide, false,
                    blackKingSide, blackQueenSide);
        }

        if (square.equals(new Position(7, 7))) {
            return new CastlingRights(
                    whiteKingSide, whiteQueenSide,
                    false, blackQueenSide);
        }

        if (square.equals(new Position(0, 7))) {
            return new CastlingRights(
                    whiteKingSide, whiteQueenSide,
                    blackKingSide, false);
        }

        return this;
    }

    /**
     * Parses the castling-rights field of a FEN string.
     */
    public static CastlingRights fromFen(String field) {
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing FEN castling-rights field");
        }

        if (field.equals("-")) {
            return none();
        }

        boolean whiteKing = false;
        boolean whiteQueen = false;
        boolean blackKing = false;
        boolean blackQueen = false;

        for (char symbol : field.toCharArray()) {
            switch (symbol) {
                case 'K' -> {
                    if (whiteKing) {
                        throw new IllegalArgumentException(
                                "Duplicate FEN castling-rights symbol: K");
                    }
                    whiteKing = true;
                }
                case 'Q' -> {
                    if (whiteQueen) {
                        throw new IllegalArgumentException(
                                "Duplicate FEN castling-rights symbol: Q");
                    }
                    whiteQueen = true;
                }
                case 'k' -> {
                    if (blackKing) {
                        throw new IllegalArgumentException(
                                "Duplicate FEN castling-rights symbol: k");
                    }
                    blackKing = true;
                }
                case 'q' -> {
                    if (blackQueen) {
                        throw new IllegalArgumentException(
                                "Duplicate FEN castling-rights symbol: q");
                    }
                    blackQueen = true;
                }
                default -> throw new IllegalArgumentException(
                        "Invalid FEN castling-rights symbol: " + symbol);
            }
        }

        return new CastlingRights(
                whiteKing, whiteQueen, blackKing, blackQueen);
    }

    /**
     * Returns the FEN representation of these rights.
     */
    public String toFen() {
        StringBuilder result = new StringBuilder();

        if (whiteKingSide) {
            result.append('K');
        }
        if (whiteQueenSide) {
            result.append('Q');
        }
        if (blackKingSide) {
            result.append('k');
        }
        if (blackQueenSide) {
            result.append('q');
        }

        return result.isEmpty() ? "-" : result.toString();
    }
}