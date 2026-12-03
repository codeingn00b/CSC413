package edu.sfsu.csc413.chess.model;

/**
 * A single move: which piece went where, and what happened as a result.
 *
 * <p>A move records enough information to be undone. That is why
 * {@code captured} is stored here rather than being recomputed later — once the
 * move has been applied, the board no longer knows what used to stand on the
 * destination square. In Week 10 this record becomes the payload of the Command
 * pattern, and {@code captured} is exactly what makes {@code undo()} possible.
 *
 * <p>Fields other than {@code from}, {@code to}, and {@code moved} are optional:
 * {@code captured} and {@code promotesTo} are {@code null} when they do not
 * apply. Use the static factory methods below rather than the canonical
 * constructor; they read better at the call site and document intent.
 *
 * @param from        the square the piece left
 * @param to          the square the piece arrived on
 * @param moved       the piece that moved
 * @param captured    the piece removed by this move, or null for a quiet move
 * @param promotesTo  the type a pawn became, or null if this is not a promotion
 */
public record Move(
        Position from,
        Position to,
        Piece moved,
        Piece captured,
        PieceType promotesTo,
        SpecialMove specialMove) {

    /**
     * A move to an empty square.
     */
    public static Move quiet(Position from, Position to, Piece moved) {
        return new Move(from, to, moved, null, null);
    }

    /**
     * A move that removes an enemy piece from the destination square.
     */
    public static Move capture(
            Position from,
            Position to,
            Piece moved,
            Piece captured) {

        return new Move(from, to, moved, captured, null);
    }

    /**
     * A pawn reaching the far rank and becoming {@code promotesTo}.
     */
    public static Move promotion(
            Position from,
            Position to,
            Piece moved,
            Piece captured,
            PieceType promotesTo) {

        return new Move(from, to, moved, captured, promotesTo);
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotesTo != null;
    }

    public enum SpecialMove {
        NORMAL,
        KING_SIDE_CASTLE,
        QUEEN_SIDE_CASTLE,
        EN_PASSANT
    }

    // Preserve compatibility with existing five-argument Move construction.
    public Move(
            Position from,
            Position to,
            Piece moved,
            Piece captured,
            PieceType promotesTo) {
        this(from, to, moved, captured, promotesTo, SpecialMove.NORMAL);
    }

    public boolean isCastle() {
        return specialMove == SpecialMove.KING_SIDE_CASTLE
                || specialMove == SpecialMove.QUEEN_SIDE_CASTLE;
    }

    public boolean isEnPassant() {
        return specialMove == SpecialMove.EN_PASSANT;
    }

    public static Move kingSideCastle(
            Position from, Position to, Piece king) {
        return new Move(
                from, to, king, null, null,
                SpecialMove.KING_SIDE_CASTLE);
    }

    public static Move queenSideCastle(
            Position from, Position to, Piece king) {
        return new Move(
                from, to, king, null, null,
                SpecialMove.QUEEN_SIDE_CASTLE);
    }

    public static Move enPassant(
            Position from, Position to, Piece pawn, Piece capturedPawn) {
        return new Move(
                from, to, pawn, capturedPawn, null,
                SpecialMove.EN_PASSANT);
    }

    /**
     * This move in the long algebraic notation the console UI reads and writes,
     * e.g. {@code "e2e4"} or {@code "e7e8q"} for a promotion.
     */
    @Override
    public String toString() {
        String result =
                from.toString() + to.toString();

        if (isPromotion()) {
            result += Character.toLowerCase(promotesTo.symbol());
        }

        return result;
    }
}