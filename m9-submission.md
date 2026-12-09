## 1. Group and Project Overview

**Group Members**
- Andrew Lin — Threefold Repetition
- Chen-Wei Fan — Fifty-Move Rule
- Hsuan-Lu Yang — DrawRule Interface, Game Integration, and Swing Notification

**Project:** Your Engine, Your Idea

The group extended the chess engine with two claimable draw conditions. The implementation supports independent draw detection strategies through a shared interface while preserving the existing game architecture.

## 2. Feature Description

The project supports two claimable draw conditions:

- **Threefold Repetition:** Detects when the same chess position occurs three times. Position identity accounts for piece placement, the side to move, castling rights, and en passant rights.
- **Fifty-Move Rule:** Detects when 100 consecutive half-moves occur without a pawn move or capture. Pawn moves and captures reset the counter.

These conditions are claimable draws. Detecting an available condition does not automatically end the game.

The stretch goal is to display the available draw reason through the Swing interface.

## 3. Implementation and Design

The integration design uses a `DrawRule` interface to separate draw detection strategies from the `Game` class.

The interface defines methods for initialization, move updates, undo handling, and retrieving an available claimable draw reason.

The `Game` class accepts an injected list of `DrawRule` implementations. It initializes the rules when a game is constructed, notifies them after successful moves and undo operations, and provides a method to retrieve the first available draw reason.

The application entry point injects both `ThreefoldRepetitionRule` and `FiftyMoveRule` into the game. The game also maintains the halfmove clock and restores it during undo operations. FEN loading preserves the halfmove clock and supports injected draw rules.

The controller uses the existing view abstraction to display a claimable draw notification without automatically ending the game.

## 4. Testing and Demonstration

The integration tests verify that injected draw rules are initialized, notified after successful moves, notified after undo operations, and queried for an available claimable draw reason.

The project also includes tests for Threefold Repetition, Fifty-Move Rule, undo behavior, FEN loading, and the existing chess engine functionality.

The latest full Maven test run completed successfully with **134 tests, 0 failures, 0 errors, and 0 skipped tests**. The existing M8 tests, including Perft tests, also pass.

# 5. Individual Contribution — Andrew Lin

## Tools

I used Java development tools and the Maven testing environment to implement and test the Threefold Repetition feature. I also used Git and GitHub for version control and collaboration with the group.

I used ChatGPT for implementation guidance, reviewing code structure, understanding integration requirements, and troubleshooting test failures.

## What It Broke

The Threefold Repetition feature required careful position comparison because two positions can look identical on the board but still be different under chess rules. Castling rights and legally available en passant captures must be considered when determining whether a position has repeated.

Undo operations also required special attention. Removing a move must remove the corresponding position from the repetition history so that a new branch does not inherit incorrect occurrence counts.

The implementation and tests addressed these cases while preserving the existing chess engine behavior.

## Requests

I worked on implementing a Threefold Repetition rule that counts the initial position and subsequent positions along the current move history.

I also worked on position identity, including piece placement, side to move, castling rights, and en passant availability. Additional testing covered undo behavior, resetting the repetition history, and ensuring that illegal moves and Perft calculations do not affect tracked positions.

## Review

My contribution implements the Threefold Repetition rule through the `ThreefoldRepetitionRule` class and the immutable `PositionKey` record.

The rule tracks positions using a stack-like history and a map of occurrence counts. When the current position occurs at least three times, the rule reports that a draw can be claimed. Undo removes the most recent position and updates its occurrence count, allowing a new move sequence to be evaluated independently.

The position key includes piece placement, side to move, castling rights, and an en passant target only when a legal en passant capture exists. It excludes move counters and piece object identities because they do not determine repetition identity.

Seven tests cover threefold detection, undo and branching, reset behavior, initialization, current-position claims, unusable en passant targets, and protection against Perft or illegal-move history pollution. The feature reports a claimable draw without automatically ending the game.

# 5. Individual Contribution — Hsuan-Lu Yang

## Tools

I used IntelliJ IDEA Community Edition 2025.2.1 for Java development, Temurin JDK 25 for compilation, and the Maven Wrapper for building and testing the project. I also used Git and GitHub for version control and collaboration.

I used ChatGPT for implementation guidance, reviewing code structure, understanding integration requirements, and troubleshooting test failures.

## What It Broke

The implementation did not require modifying or removing existing M8 tests. The original chess engine functionality remained intact.

During development, I initially encountered test failures because I used an empty `Board` instead of the standard starting position in the integration tests. I corrected the test setup to use `BoardFactory.standard()`.

I also identified and corrected issues involving halfmove clock updates during moves, clock restoration during undo, and rebuilding the Fifty-Move Rule's undo history. The final full test suite passed with 134 tests and no failures or errors.

## Requests

I requested implementation guidance for designing a `DrawRule` interface that supports multiple independent draw conditions.

I also requested help integrating injected draw rules into the `Game` class, ensuring that rules receive notifications after successful moves and undo operations, and displaying claimable draw notifications through the existing view abstraction.

I emphasized that claimable draw conditions must not automatically terminate the game.

I further requested help preserving the FEN halfmove clock and initializing injected draw rules when loading a position from FEN.

## Review

My contribution provides the integration foundation for the group's draw-rule feature.

The `DrawRule` interface separates draw detection strategies from the `Game` class. The game accepts an injected list of rules, initializes them, notifies them after moves and undos, and exposes the first available claimable draw reason.

I integrated both concrete draw rules into the application entry point. I also ensured that the halfmove clock is updated after each move and restored during undo operations. FEN loading now preserves the halfmove clock and supports draw-rule injection.

The controller displays the notification through `BoardView.showMessage()` without changing the game's terminal status.

The integration tests cover rule initialization, move notification, undo notification, and retrieval of a claimable draw reason. The final full test suite passed with 134 tests, 0 failures, and 0 errors.

# 5. Individual Contribution — Chen-Wei Fan

## Tools

I used Java development tools and the Maven testing environment to implement and test the Fifty-Move Rule. I also used Git and GitHub for version control and collaboration with the group. I used ChatGPT for implementation guidance, reviewing code structure, understanding integration requirements, and troubleshooting test failures.

## What It Broke

The Fifty-Move Rule required accurate tracking of half-moves since the most recent pawn move or capture. The counter must reset after either event and must be restored correctly when a move is undone.

Another important consideration was rebuilding the counter from an existing game history. The implementation needed to identify the most recent pawn move or capture rather than simply counting every move in the history.

The implementation and tests addressed these requirements while preserving the existing game behavior.

## Requests

I worked on implementing the Fifty-Move Rule as a claimable draw condition. The rule needed to detect when 100 consecutive half-moves had occurred without a pawn move or capture.

I also worked on resetting the counter after pawn moves and captures, restoring previous counter values during undo, and rebuilding the counter from existing game history.

## Review

My contribution implements the Fifty-Move Rule through the `FiftyMoveRule` class.

The implementation maintains a halfmove clock and a stack of previous clock values. It resets the counter after a pawn move or capture, increments it after other moves, and restores the previous value when a move is undone. When the counter reaches 100, the rule reports that a draw can be claimed without automatically ending the game.

The implementation also supports initialization from the game's existing halfmove clock and rebuilding its undo history from recorded moves.

Seven tests verify the 100-half-move threshold, pawn-move and capture resets, undo restoration, history reconstruction, and undo after resetting from existing history.
