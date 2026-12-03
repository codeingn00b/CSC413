package edu.sfsu.csc413.chess.model;

import edu.sfsu.csc413.chess.factory.PieceFactory;
import java.util.ArrayList;
import java.util.List;

public class Board {
    private final Piece[][] squares;

    public Board() {
        squares = new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];
    }

    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    public boolean isEmpty(Position position) {
        return pieceAt(position) == null;
    }

    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    /**
     * Applies a move without checking whether the move is legal.
     *
     * <p>Game is responsible for deciding whether a move is allowed.
     * Board only stores the resulting position.
     *
     * <p>For a promotion, the pawn is replaced by a new piece of the
     * promoted type and the pawn's colour.
     */
    public void apply(Move move) {
        if (move.isCastle()) {
            Position from = move.from();
            Position to = move.to();

            // Move the king.
            place(from, null);
            place(to, move.moved());

            // Move the rook.
            int rank = from.rank();

            if (move.specialMove() == Move.SpecialMove.KING_SIDE_CASTLE) {
                Position rookFrom = new Position(7, rank);
                Position rookTo = new Position(5, rank);

                Piece rook = pieceAt(rookFrom);
                place(rookFrom, null);
                place(rookTo, rook);
            } else {
                Position rookFrom = new Position(0, rank);
                Position rookTo = new Position(3, rank);

                Piece rook = pieceAt(rookFrom);
                place(rookFrom, null);
                place(rookTo, rook);
            }

            return;
        }

        if (move.isEnPassant()) {
            Position from = move.from();
            Position to = move.to();

            // Remove the moving pawn from its original square.
            place(from, null);

            // Remove the captured pawn from the square behind the target.
            Position capturedSquare = new Position(to.file(), from.rank());
            place(capturedSquare, null);

            // Place the moving pawn on the target square.
            place(to, move.moved());

            return;
        }
        place(move.from(), null);

        Piece piece = move.moved();

        if (move.isPromotion()) {
            piece = PieceFactory.create(
                    move.promotesTo(),
                    move.moved().color());
        }

        place(move.to(), piece);
    }

    /**
     * Undoes a move by restoring the moved piece to its original square
     * and restoring the captured piece, if any, to the destination square.
     */
    public void undo(Move move) {
        if (move.isCastle()) {
            Position from = move.from();
            Position to = move.to();

            // Move the king back.
            place(to, null);
            place(from, move.moved());

            // Move the rook back.
            int rank = from.rank();

            if (move.specialMove() == Move.SpecialMove.KING_SIDE_CASTLE) {
                Position rookFrom = new Position(5, rank);
                Position rookTo = new Position(7, rank);

                Piece rook = pieceAt(rookFrom);
                place(rookFrom, null);
                place(rookTo, rook);
            } else {
                Position rookFrom = new Position(3, rank);
                Position rookTo = new Position(0, rank);

                Piece rook = pieceAt(rookFrom);
                place(rookFrom, null);
                place(rookTo, rook);
            }

            return;
        }

        if (move.isEnPassant()) {
            Position from = move.from();
            Position to = move.to();

            // Remove the moving pawn from its destination.
            place(to, null);

            // Restore the moving pawn.
            place(from, move.moved());

            // Restore the captured pawn.
            Position capturedSquare = new Position(to.file(), from.rank());
            place(capturedSquare, move.captured());

            return;
        }
        place(move.from(), move.moved());
        place(move.to(), move.captured());
    }

    public List<Position> positionsOf(Color color) {
        List<Position> positions = new ArrayList<>();

        for (int file = 0; file < Position.BOARD_SIZE; file++) {
            for (int rank = 0; rank < Position.BOARD_SIZE; rank++) {
                Piece piece = squares[file][rank];

                if (piece != null && piece.color() == color) {
                    positions.add(new Position(file, rank));
                }
            }
        }
        return positions;
    }
        /**
         * Returns the position of the king of the specified color.
         *
         * @param color the color of the king to find
         * @return the king's position, or null if the king is not on the board
         */
    public Position kingPosition(Color color) {
        for (Position position : positionsOf(color)) {
            Piece piece = pieceAt(position);
            if (piece.type() == PieceType.KING) {return position;}
            }
            return null;
    }




    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        for (int rank = Position.BOARD_SIZE - 1; rank >= 0; rank--) {
            int emptyCount = 0;

            for (int file = 0; file < Position.BOARD_SIZE; file++) {
                Piece piece = squares[file][rank];

                if (piece == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        result.append(emptyCount);
                        emptyCount = 0;
                    }

                    result.append(piece.symbol());
                }
            }

            if (emptyCount > 0) {
                result.append(emptyCount);
            }

            if (rank > 0) {
                result.append('/');
            }
        }

        return result.toString();
    }
}