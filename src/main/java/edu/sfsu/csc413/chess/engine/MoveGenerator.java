package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.King;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Pawn;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Rook;

import java.util.ArrayList;
import java.util.List;
/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class holds no state. All required information is passed
 * through method parameters, so its methods are static.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Returns every move of the specified color that does not leave
     * its own king in check.
     *
     * @param board the current board
     * @param color the color whose legal moves are requested
     * @return the list of legal moves
     */
    public static List<Move> legalMoves(Board board, Color color) {
        List<Move> legalMoves = new ArrayList<>();

        for (Move move : pseudoLegalMoves(board, color)) {
            board.apply(move);

            boolean leavesKingInCheck;
            try {
                leavesKingInCheck = isInCheck(board, color);
            } finally {
                board.undo(move);
            }

            if (!leavesKingInCheck) {
                legalMoves.add(move);
            }
        }

        return legalMoves;
    }

    /**
     * Returns whether the specified square is attacked by any piece
     * of the attacking color.
     *
     * @param board the board to inspect
     * @param target the square being attacked
     * @param attacker the color of the attacking pieces
     * @return true if the target square is attacked
     */
    public static boolean isAttacked(
            Board board, Position target, Color attacker) {

        for (Position from : board.positionsOf(attacker)) {
            Piece piece = board.pieceAt(from);

            if (piece.attacks(board, from, target)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns whether the king of the specified color is attacked
     * by a piece of the opposite color.
     *
     * @param board the board to inspect
     * @param color the color of the king
     * @return true if the king is in check; false if no king exists
     */
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.kingPosition(color);

        if (king == null) {
            return false;
        }

        Color attacker =
                color == Color.WHITE ? Color.BLACK : Color.WHITE;

        return isAttacked(board, king, attacker);
    }

    /**
     * Returns every geometrically possible move for the specified color,
     * without filtering for king safety.
     */
    /**
     * Determines the current game status for the side to move.
     *
     * @param board the current board
     * @param sideToMove the color whose turn it is
     * @return the current game status
     */
    public static GameStatus status(Board board, Color sideToMove) {
        boolean inCheck = isInCheck(board, sideToMove);
        boolean hasLegalMoves = !legalMoves(board, sideToMove).isEmpty();

        if (hasLegalMoves) {
            return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
        }

        return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
    }

    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();

        for (Position from : board.positionsOf(color)) {
            moves.addAll(
                    board.pieceAt(from).pseudoLegalMoves(board, from)
            );
        }

        return moves;
    }
    /**
     * Generates legal moves using the complete game state.
     * This includes castling and en passant.
     */
    public static List<Move> legalMoves(Game game) {
        Board board = game.board();
        Color color = game.sideToMove();

        List<Move> candidates = new ArrayList<>(
                pseudoLegalMoves(board, color));

        addEnPassantMoves(game, candidates);
        addCastlingMoves(game, candidates);

        List<Move> legal = new ArrayList<>();

        for (Move move : candidates) {
            board.apply(move);
            try {
                if (!isInCheck(board, color)) {
                    legal.add(move);
                }
            } finally {
                board.undo(move);
            }
        }

        return legal;
    }

    /**
     * Adds en passant moves available for the current player.
     */
    private static void addEnPassantMoves(
            Game game, List<Move> candidates) {

        Position target = game.enPassantTarget();

        if (target == null) {
            return;
        }

        Board board = game.board();
        Color color = game.sideToMove();
        Color opponent = color.opposite();

        int requiredPawnRank = (color == Color.WHITE) ? 4 : 3;
        int requiredTargetRank = (color == Color.WHITE) ? 5 : 2;

        if (target.rank() != requiredTargetRank || !board.isEmpty(target)) {
            return;
        }

        Position capturedSquare =
                new Position(target.file(), requiredPawnRank);

        Piece capturedPiece = board.pieceAt(capturedSquare);

        if (!(capturedPiece instanceof Pawn)
                || !board.positionsOf(opponent).contains(capturedSquare)) {
            return;
        }

        for (Position from : board.positionsOf(color)) {
            Piece piece = board.pieceAt(from);

            if (!(piece instanceof Pawn)) {
                continue;
            }

            if (from.rank() != requiredPawnRank
                    || Math.abs(from.file() - target.file()) != 1) {
                continue;
            }

            candidates.add(new Move(
                    from,
                    target,
                    piece,
                    capturedPiece,
                    null,
                    Move.SpecialMove.EN_PASSANT));
        }
    }

    /**
     * Adds castling moves when the rights, pieces, path, and king safety
     * conditions are satisfied.
     */
    private static void addCastlingMoves(
            Game game, List<Move> candidates) {

        Board board = game.board();
        Color color = game.sideToMove();

        int rank = (color == Color.WHITE) ? 0 : 7;

        Position kingFrom = new Position(4, rank);
        Piece king = board.pieceAt(kingFrom);

        if (!(king instanceof King)
                || !board.positionsOf(color).contains(kingFrom)) {
            return;
        }

        // The king cannot castle while currently in check.
        if (isInCheck(board, color)) {
            return;
        }

        // King-side castling: e1-g1 or e8-g8.
        if (game.castlingRights().canCastle(color, true)) {
            Position rookFrom = new Position(7, rank);
            Position transit = new Position(5, rank);
            Position destination = new Position(6, rank);

            Piece rook = board.pieceAt(rookFrom);

            if (rook instanceof Rook
                    && board.positionsOf(color).contains(rookFrom)
                    && board.isEmpty(transit)
                    && board.isEmpty(destination)
                    && isKingStepSafe(board, kingFrom, transit, king, color)
                    && isKingStepSafe(board, kingFrom, destination, king, color)) {

                candidates.add(new Move(
                        kingFrom,
                        destination,
                        king,
                        null,
                        null,
                        Move.SpecialMove.KING_SIDE_CASTLE));
            }
        }

        // Queen-side castling: e1-c1 or e8-c8.
        if (game.castlingRights().canCastle(color, false)) {
            Position rookFrom = new Position(0, rank);
            Position transit = new Position(3, rank);
            Position destination = new Position(2, rank);
            Position extraPathSquare = new Position(1, rank);

            Piece rook = board.pieceAt(rookFrom);

            if (rook instanceof Rook
                    && board.positionsOf(color).contains(rookFrom)
                    && board.isEmpty(extraPathSquare)
                    && board.isEmpty(transit)
                    && board.isEmpty(destination)
                    && isKingStepSafe(board, kingFrom, transit, king, color)
                    && isKingStepSafe(board, kingFrom, destination, king, color)) {

                candidates.add(new Move(
                        kingFrom,
                        destination,
                        king,
                        null,
                        null,
                        Move.SpecialMove.QUEEN_SIDE_CASTLE));
            }
        }
    }

    /**
     * Temporarily moves the king one square to check whether that square
     * is attacked. The original board is restored afterward.
     */
    private static boolean isKingStepSafe(
            Board board,
            Position from,
            Position to,
            Piece king,
            Color color) {

        Move temporaryMove = new Move(from, to, king, null, null);

        board.apply(temporaryMove);
        try {
            return !isInCheck(board, color);
        } finally {
            board.undo(temporaryMove);
        }
    }

}
