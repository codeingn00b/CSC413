# M9 Pitch — Draw Rules

## 1. Group

**Group Members and Responsibilities**

| Member | GitHub Username | Responsibility |
|---|---|---|
| Andrew Lin | `zawaqt` | Threefold Repetition Detection |
| Chen-Wei Fan | `waynefan20050206-png` | Fifty-Move Rule Detection |
| Hsuan-Lu Yang | `codeingn00b` | Draw Rule Interface, Game Integration, and Swing Notification |

Each member is responsible for implementing, testing, documenting, and explaining their assigned part.

## 2. The Idea

We will extend our chess engine with draw detection for the Threefold Repetition Rule and the Fifty-Move Rule, using a shared DrawRule interface to integrate both features into the existing Game architecture.

## 3. Why It's Interesting

We want to learn how to implement additional chess rules while maintaining the existing engine architecture. This project will help us understand game-state tracking, interfaces, dependency inversion, and how to maintain consistency when moves are played or undone.

## 4. Base Goal

Our base goal is to implement two draw-detection features:

- **Threefold Repetition:** Detect when the same chess position has occurred at least three times during a game. Position comparison must account for the side to move and all relevant rights that affect legal moves, including castling and en passant rights.
- **Fifty-Move Rule:** Track consecutive half-moves without a pawn move or capture. Detect the condition when the counter reaches 100 half-moves.

Both features will report their respective draw conditions through the existing game architecture. We will preserve the existing M8 functionality and tests.

## 5. Stretch Goal

Our stretch goal is to display draw notifications in the Swing chess view.

When a draw condition is detected, the interface will display the reason, such as Threefold Repetition or Fifty-Move Rule, so players can understand why the position qualifies for a draw.

## 6. How We'll Know It Works

**Base Goal Checks**

- Threefold Repetition: Create a known sequence of legal moves that returns to the same position three times. Verify that the engine detects the condition on the third occurrence.
- Fifty-Move Rule: Create a legal sequence of 100 consecutive half-moves without pawn moves or captures. Verify that the engine detects the condition at the correct threshold.
- Reset behavior: Verify that a pawn move or capture resets the fifty-move counter.
- Undo behavior: Verify that undoing a move restores the correct draw-related state.
- Position comparison: Verify that positions with different sides to move or different relevant castling/en passant rights are not incorrectly treated as identical.

**Stretch Goal Check**

Run a game in the Swing view that reaches each draw condition and verify that the correct draw notification is displayed.

All existing M8 tests and the published perft tests must continue to pass without changing or deleting the original tests.

## 7. What It Breaks

Our current engine primarily tracks the board, move history, and side to move. It does not yet provide a complete shared mechanism for tracking and evaluating draw conditions.

This feature challenges the assumption that the current game state can be determined only from the board and the current side to move. Draw detection also requires historical information and additional game-state tracking.

We expect to work with the following classes and components:

- `Game.java`: Integrate draw detection and maintain draw-related game state.
- `Board.java`: Provide the position information needed for position comparison.
- `Move.java`: Provide move information needed to identify pawn moves and captures.
- `DrawRule.java`: A new interface for draw-rule evaluation.
- `ThreefoldRepetitionRule.java`: Implement repetition detection.
- `FiftyMoveRule.java`: Implement the half-move counter and threshold detection.
- `PositionKey.java`: Represent the relevant state of a chess position.
- Swing view classes: Display draw notifications for the stretch goal.

We will avoid changing the move-generation algorithm unless implementation requires it. Any necessary changes to existing classes will be documented in `DECISIONS.md`.

## 8. Risk

The main risks are incorrect position comparison, inaccurate half-move counting, and maintaining correct state when moves are undone.

Threefold Repetition requires more than comparing piece placement. Fifty-Move Rule detection must correctly reset the counter after pawn moves and captures.

If the full implementation is not completed, we will demonstrate the working parts, run the tests that pass, identify the remaining issues, and document the decisions and limitations honestly.

We will preserve all 83 existing M8 tests and the published perft tests throughout development.
