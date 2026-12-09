# M8 Design Decisions



## 1. Castling Rights Storage and Updates



### Context

Castling availability cannot be determined from the current board position alone. A king or rook may have moved and returned to its original square. The engine must also handle a rook being captured on its original square.



### Options

- Infer castling availability from the current positions of the king and rooks.

- Store four independent castling rights and update them whenever relevant moves occur.



### Decision

Use a `CastlingRights` record with four boolean values: white kingside, white queenside, black kingside, and black queenside. Remove the corresponding rights when a king moves, when a rook moves from its original corner, or when a rook is captured on its original corner.



### How we'd know it's wrong

The decision would be wrong if a king or rook could move away and return and still castle, or if capturing a rook on its original square failed to remove the corresponding castling right.



## 2. En Passant Availability



### Context

En passant is legal only immediately after an opponent moves a pawn forward two squares. The engine must remember the target square for exactly the next turn and clear it after another move.



### Options

- Infer en passant availability from the current pawn positions.

- Store an explicit en passant target square in the game state.



### Decision

Store an `enPassantTarget` position in `Game`. Set it when a pawn moves two squares and clear it after every other move. Restore the previous target when undoing a move.



### How we'd know it's wrong

The decision would be wrong if en passant remained available after another move, captured the wrong pawn, or allowed a move that exposed the moving side's king to check.



## 3. Special Move Representation and Undo



### Context

Castling and en passant change more than the usual source and destination squares. The engine must represent these moves clearly and restore every affected piece and game-state field during undo.



### Options

- Infer special moves from piece positions and move coordinates.

- Add an explicit special-move type to `Move`.



### Decision

Add a `SpecialMove` enum with `NORMAL`, `KING_SIDE_CASTLE`, `QUEEN_SIDE_CASTLE`, and `EN_PASSANT`. Use this information in `Board.apply()` and `Board.undo()`. Save the previous side to move, castling rights, and en passant target in `Game` before applying each move.



### How we'd know it's wrong

The decision would be wrong if undoing castling failed to restore the rook, undoing en passant failed to restore the captured pawn, or undoing any move failed to restore the previous castling rights, en passant target, side to move, or move history.



# M9 Design Decisions



## Chen-Wei Fan — Fifty-Move Rule State and Undo



### Context

The fifty-move rule depends on the number of half-moves since the latest pawn
move or capture. That value changes after every move and must return to its
exact earlier value when a move is undone.



### Options

- Add a half-move counter and its undo handling directly to `Game`.

- Implement the counter as an independent `DrawRule` and keep a stack of its
  earlier values.



### Decision

因為職責分離，以及 Undo 需要精確還原可變狀態。

`FiftyMoveRule` therefore owns the half-move clock and a stack of previous
clock values. `Game` integration can call the shared `DrawRule` methods without
containing the details of this rule.



### How we'd know it's wrong

`FiftyMoveRuleTest` checks 99 versus 100 half-moves, reset after both pawn moves
and captures, undo after a reset, rebuilding from existing history, and undo
after rebuilding. The full Maven run also keeps every M8 Perft count green.
