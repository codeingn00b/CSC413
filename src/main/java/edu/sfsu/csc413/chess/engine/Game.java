
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.King;
import edu.sfsu.csc413.chess.model.Pawn;
import edu.sfsu.csc413.chess.model.Rook;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, its special-move state,
 * the move history, and the side to move.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    /*
     * State snapshots are kept separately from the public move history.
     * This allows undo to restore metadata without changing history()'s API.
     */
    private final List<GameState> previousStates = new ArrayList<>();

    private Color sideToMove;

    private CastlingRights castlingRights;

    private Position enPassantTarget;

    private record GameState(
            Color sideToMove,
            CastlingRights castlingRights,
            Position enPassantTarget) {
    }

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(
                BoardFactory.standard(),
                Color.WHITE,
                CastlingRights.all(),
                null
        );
    }

    /**
     * Starts a game from a given board.
     *
     * A manually supplied board does not automatically grant castling rights.
     * Use the four-argument constructor when loading a position with known
     * castling and en passant state.
     */
    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, CastlingRights.none(), null);
    }

    /**
     * Starts a game with complete position metadata.
     */
    public Game(
            Board board,
            Color sideToMove,
            CastlingRights castlingRights,
            Position enPassantTarget) {

        if (board == null || sideToMove == null || castlingRights == null) {
            throw new IllegalArgumentException(
                    "Board, side to move, and castling rights cannot be null");
        }

        this.board = board;
        this.sideToMove = sideToMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    public CastlingRights castlingRights() {
        return castlingRights;
    }

    public Position enPassantTarget() {
        return enPassantTarget;
    }

    /**
     * The moves played so far, oldest first.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(this);
    }

    /**
     * Finds the legal move matching coordinate notation.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }

        return Optional.empty();
    }

    /**
     * Returns the current status of the game.
     */
    public GameStatus status() {
        List<Move> moves = legalMoves();
        boolean inCheck = MoveGenerator.isInCheck(board, sideToMove);

        if (moves.isEmpty()) {
            return inCheck
                    ? GameStatus.CHECKMATE
                    : GameStatus.STALEMATE;
        }

        return inCheck
                ? GameStatus.CHECK
                : GameStatus.IN_PROGRESS;
    }

    public boolean isGameOver() {
        return status().isGameOver();
    }

    /**
     * Saves the previous metadata, applies the move, and passes the turn.
     * Updates castling rights and en passant availability as necessary.
     */
    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }

        // Save the previous game state for undo.
        previousStates.add(
                new GameState(sideToMove, castlingRights, enPassantTarget));

        CastlingRights updatedRights = castlingRights;

        // Moving a king removes both castling rights.
        if (move.moved() instanceof King) {
            updatedRights = updatedRights.withoutKing(sideToMove);
        }

        // Moving a rook from its original corner removes its castling right.
        if (move.moved() instanceof Rook) {
            updatedRights = updatedRights.withoutRookAt(move.from());
        }

        // Capturing a rook on its original corner removes its castling right.
        if (move.captured() instanceof Rook) {
            updatedRights = updatedRights.withoutRookAt(move.to());
        }

        // En passant is available only immediately after a pawn moves two squares.
        Position nextEnPassantTarget = null;

        if (move.moved() instanceof Pawn
                && Math.abs(move.to().rank() - move.from().rank()) == 2) {
            nextEnPassantTarget = new Position(
                    move.from().file(),
                    (move.from().rank() + move.to().rank()) / 2);
        }

        board.apply(move);
        history.add(move);

        castlingRights = updatedRights;
        enPassantTarget = nextEnPassantTarget;
        sideToMove = sideToMove.opposite();
    }

    /**
     * Undoes the most recent move and restores its previous metadata.
     */
    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }

        Move move = history.remove(history.size() - 1);

        board.undo(move);

        GameState previous =
                previousStates.remove(previousStates.size() - 1);

        sideToMove = previous.sideToMove();
        castlingRights = previous.castlingRights();
        enPassantTarget = previous.enPassantTarget();

        return Optional.of(move);
    }
}
