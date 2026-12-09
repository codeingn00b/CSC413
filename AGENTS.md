# Instructions for Coding Agents

This repository is implementing the approved M9 draw-rules pitch. M8 must stay
green, including all published Perft counts. Read `m9-pitch.md` before changing
M9 code and preserve the ownership recorded there.

## Ownership

- Andrew Lin (`zawaqt`) owns threefold-repetition detection.
- Chen-Wei Fan (`waynefan20050206-png`) owns fifty-move-rule detection.
- Hsuan-Lu Yang (`codeingn00b`) owns the `DrawRule` interface, `Game`
  integration, and Swing notification.

Do not rewrite another member's part. Shared integration changes should remain
small and compatible with the `DrawRule` interface.

## Do

- Add M9 behavior behind `DrawRule` implementations.
- Use only the JDK and JUnit.
- Add focused tests for thresholds, reset behavior, and undo.
- Keep all existing M8 tests unchanged and green.
- Preserve correct state when `Game.undoLastMove()` or a rule's `undo()` runs.
- Record necessary changes to existing code in `DECISIONS.md`.

## Don't

- Don't modify or delete existing tests to make M9 pass.
- Don't change move generation for draw detection.
- Don't copy code from outside this group's shared repository.
- Don't create `submit-m9` or push unless the user explicitly asks.
- Don't write a member's reflective M9 section for them; their own words are
  required. Agents may verify facts, locations, and test results.

## Check Your Work

- Run `./mvnw test` and report the exact totals.
- Verify the fifty-move rule becomes claimable at 100 half-moves, resets after
  a pawn move or capture, and restores its previous count on undo.
- Verify M8 Perft still leaves the entire game state unchanged.
- Review `git diff` before committing and keep each member's work separable.
