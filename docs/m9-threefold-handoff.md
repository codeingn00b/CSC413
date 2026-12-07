# M9 threefold repetition: agent-generated engineering facts

This is a technical handoff, not Andrew Lin's personal write-up or evidence
of a student-only code review. Code and this record were prepared with Codex.
The pitch assigns threefold repetition to Andrew Lin (`zawaqt`).

## Scope and baseline

- Base commit: `5d256f7` in `codeingn00b/CSC413`.
- Baseline: `mvnw.cmd test`, 110 tests passed on December 7, 2026.
- Final component branch: the same command passed 122 tests (110 unchanged
  existing cases plus 12 new cases), with no failures, errors, or skips.
- Existing `DrawRule` interface is unchanged and implemented by the new rule.
- No existing production or test file, pitch, or dependency was changed.
- Game integration, fifty-move tracking, and Swing notifications belong to the
  other pitch responsibilities. They are not implemented by this branch.

## API for the integration owner

```java
DrawRule repetition = new ThreefoldRepetitionRule();
repetition.reset(game); // before the first move; initial position counts once

// After a successful game.play(move):
repetition.onMove(game, move);

// Once per successful game.undoLastMove():
repetition.undo();

// Display a claim opportunity, not an automatic game-over state:
Optional<String> reason = repetition.claimableDrawReason();
```

`reset` at a loaded FEN starts a new known line; FEN cannot reconstruct earlier
occurrences. Invoke `onMove` exactly once after a successful move; do not invoke
it on rejected moves. Undo removes only the latest recorded occurrence and
retains the initial position. Reset on a new game. This stateful rule instance
must not be shared between games.

`PositionKey.from(Game)` captures board placement as a string, side to move,
all four castling rights, and the en passant square only when at least one
legal en passant capture exists. It uses the existing legal-move generator
to include king safety; it does not duplicate movement rules. Lookup does not
retain a mutable board. Move counters and piece object identities are excluded.

Reference: [FIDE Laws of Chess, 9.2.3](https://handbook.fide.com/chapter/E012023).
The rule reports an already-repeated current position. Claims based on an
intended move (9.2.1.1), automatic fivefold draws, and draw-claim UI are outside
this component's scope. The integration owner must handle these explicitly
if the group chooses to support them.

## Checks

Run all tests from the repository root:

```powershell
.\mvnw.cmd test
```

Focused component checks:

```powershell
.\mvnw.cmd '-Dtest=PositionKeyTest,ThreefoldRepetitionRuleTest' test
```

New checks cover initial position counted once; claim only on the third
occurrence; undo and alternate branches; reset; a claim disappearing when
leaving that position; both colors' legal en passant; irrelevant and pinned
en passant; each castling flag even when its path is blocked; side, type,
color and placement differences; immutable keys; exact board-object
restoration; and perft not polluting the separately notified rule.

The perft check here exercises the unintegrated rule. After Game integration,
rerun it and verify automatic callbacks are also balanced by undo.

## Student-owned documentation still required

M9 requires students to write their own sentences. This factual handoff does
not fill that requirement. Andrew's new `DECISIONS.md` entry and personal
sections 5–8 of `m9-submission.md` still need his own writing, including actual
requests, file/line references, and his review decisions. No final M9 tag is
created by this component branch.
