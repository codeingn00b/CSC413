# M8 Submission Report
**Student:** Hsuan-Lu Yang


## 1. Implementation Overview



For Milestone 8, I extended the chess engine to support castling, en passant, FEN loading, and Perft testing.



The implementation includes:



- Castling for both players, including kingside and queenside castling.

- En passant, including the requirement that the move must be made immediately after the opponent's two-square pawn move.

- FEN parsing for piece placement, active color, castling rights, en passant target, halfmove clock, and fullmove number.

- Perft node counting with game-state restoration after each recursive branch.



The main implementation changes were made in `Game.java`, `MoveGenerator.java`, `Board.java`, and `Move.java`. I also added `CastlingRights.java`, `Fen.java`, and `Perft.java`.



## 2. Tools and Development Process



I used IntelliJ IDEA, Java 25, Maven, Git, Windows Command Prompt, and ChatGPT discussions for implementation planning, troubleshooting, and code review.



I did not use a separate external coding agent such as Cursor, GitHub Copilot, or Claude Code. I discussed implementation decisions and potential problems with ChatGPT, manually made the code changes, and verified the results through Maven tests.

The ChatGPT discussions focused on several specific tasks:

- Planning how to represent castling rights and en passant state.
- Reviewing special-move generation and undo logic.
- Troubleshooting FEN validation and adding negative test cases.
- Reviewing Perft results and using divide output to examine castling branches.
- Reviewing Git status, code locations, and submission documentation.

ChatGPT provided suggestions and code-review feedback. I manually evaluated and applied the changes, then used Maven tests and benchmark runs to verify the implementation. No separate coding agent was used.

## 3. Initial Gap and Classes Changed



The M7 engine already supported ordinary chess moves, but it needed additional state and move-handling logic for M8.



The main gaps were:



- The game needed to track castling rights independently of the current board arrangement.

- The game needed to remember and clear the en passant target at the correct time.

- The board needed to apply and undo special moves that affect more than two squares.

- The project needed a FEN loader and a recursive Perft implementation.



The main classes changed or added were:



| File | Purpose |

|---|---|

| `Game.java` | Tracks castling rights and en passant state; restores metadata during undo |

| `MoveGenerator.java` | Generates and validates castling and en passant moves |

| `Board.java` | Applies and undoes special moves |

| `Move.java` | Represents special move types |

| `CastlingRights.java` | Stores and updates the four castling rights |

| `Fen.java` | Loads a game position from FEN |

| `Perft.java` | Counts legal move-tree nodes recursively |

| `PerftTest.java` | Tests standard Perft positions and state restoration |

| `FenTest.java` | Tests FEN parsing and invalid input |



## 4. Test-First Development and Initial Red Results



I added Perft characterization tests before completing the implementation.



The initial test run contained 94 tests and produced five failures:



| Position | Depth | Expected | Initial Result |

|---|---:|---:|---:|

| Kiwipete | 1 | 48 | 46 |

| Kiwipete | 2 | 2,039 | 1,865 |

| Kiwipete | 3 | 97,862 | 86,585 |

| Position 3 | 3 | 2,812 | 2,810 |

| Position 3 | 4 | 43,238 | 43,087 |



The starting position tests passed at depths 1 through 4. Position 3 also passed at depths 1 and 2.



The initial Kiwipete result showed that the engine was missing legal moves. The implementation was then extended and tested against the standard Perft counts.



## 5. Perft Divide and Controlled Fault Injection



The Kiwipete root divide produced 48 legal moves. The two castling branches were:



- `e1g1`: 43 nodes at depth 2.

- `e1c1`: 43 nodes at depth 2.



The complete depth-2 count was 2,039.



I also performed a controlled fault-injection experiment in a temporary diagnostic program. The experiment deliberately skipped castling moves before traversing the root branches.



With both castling branches excluded:



- The root move count decreased from 48 to 46.

- The depth-2 node count decreased from 2,039 to 1,953.

- The missing 86 nodes corresponded to the two castling branches, each contributing 43 nodes.



This was a deliberate diagnostic experiment, not a claim that the final implementation contained this bug. It demonstrated that Perft divide can identify the contribution of individual move branches and reveal missing special moves.



## 6. Code Review

I reviewed the implementation with particular attention to the following code locations:

| File and Lines | What I Checked | Review Decision                                                       |
|---|---|-----------------------------------------------------------------------|
| `Game.java: 156–177` | Move validation, saving previous game state, and updating castling rights and en passant state | Keep metadata changes together with move application                  |
| `Game.java: 203–213` | Undoing moves and restoring previous metadata | Restore the previous game state after undo                            |
| `MoveGenerator.java: 142–143, 164–210` | En passant candidate generation and validation | Generate en passant only when the target and captured pawn are valid  |
| `MoveGenerator.java: 220–286` | Castling rights, rook position, empty path, and king safety | Reject castling when the king is in, passes through, or ends in check |
| `MoveGenerator.java: 298–313` | Temporary king movement for safety checking | Apply and undo the temporary move during validation                   |
| `Board.java: 36–47, 100–111` | Castling application and undo | Move and restore the rook together with king                          |


## 7. Comparison and Validation

The final implementation was validated using the standard starting position, Kiwipete, and Position 3 Perft counts.

The latest complete Maven test run reported:

- Tests run: 110
- Failures: 0
- Errors: 0
- Skipped: 0
- Result: BUILD SUCCESS
- Total time: 18.069 seconds

The starting position reached the expected depth-4 count of 197,281 nodes.

I performed two independent depth-4 benchmark runs:

| Run | Position | Depth | Nodes | Runtime |
|---|---|---:|---:|---:|
| First | Starting Position | 4 | 197,281 | 5,138.884 ms |
| Second | Starting Position | 4 | 197,281 | 5,267.435 ms |

Both runs produced the expected node count. The second run was approximately 128.551 milliseconds, or 2.50%, slower than the first run. This small difference can result from normal execution variability, including JVM and system activity.

The matching node counts confirm that both benchmark runs produced the expected Perft result.

## 8. Conclusion



Milestone 8 extended the chess engine with special-move support, FEN loading, and Perft validation. The initial failing tests helped identify missing move-generation behavior. The final test suite passed all 110 tests, and the standard Perft positions produced the expected node counts.



The implementation also preserves game state during recursive Perft traversal by undoing each move and restoring the associated metadata.
