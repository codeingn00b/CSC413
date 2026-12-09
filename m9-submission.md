# 1. Group and Project Overview

**Group Members**

- Andrew Lin (`zawaqt`) — Threefold Repetition
- Chen-Wei Fan (`waynefan20050206-png`) — Fifty-Move Rule
- Hsuan-Lu Yang (`codeingn00b`) — DrawRule Interface, Game Integration, and Swing Notification

**Project:** Your Engine, Your Idea

The group extended the chess engine with two claimable draw conditions. The implementation supports independent draw detection strategies through a shared interface while preserving the existing game architecture.

# 2. Feature Description

The project supports two claimable draw conditions:

- **Threefold Repetition:** Detects when the same chess position occurs three times. Position identity accounts for piece placement, the side to move, castling rights, and en passant rights when a legal en passant capture is available.
- **Fifty-Move Rule:** Detects when 100 consecutive half-moves occur without a pawn move or capture. Pawn moves and captures reset the counter.

These conditions are claimable draws. Detecting an available condition does not automatically end the game.

The stretch goal is to display the available draw reason through the Swing interface.

# 3. Implementation and Design

The integration design uses a `DrawRule` interface to separate draw detection strategies from the `Game` class.

The interface defines methods for initialization, move updates, undo handling, and retrieving an available claimable draw reason.

The `Game` class accepts an injected list of `DrawRule` implementations. It initializes the rules when a game is constructed, notifies them after successful moves and undo operations, and provides a method to retrieve the first available draw reason.

The application entry point injects both `ThreefoldRepetitionRule` and `FiftyMoveRule` into the game. The game also maintains the halfmove clock and restores it during undo operations. FEN loading preserves the halfmove clock and supports injected draw rules.

The controller uses the existing view abstraction to display a claimable draw notification without automatically ending the game.

# 4. Testing and Demonstration

The integration tests verify that injected draw rules are initialized, notified after successful moves, notified after undo operations, and queried for an available claimable draw reason.

The project also includes tests for Threefold Repetition, Fifty-Move Rule, undo behavior, FEN loading, and existing chess engine functionality.

The latest full Maven test run completed successfully with **134 tests, 0 failures, 0 errors, and 0 skipped tests**. The existing M8 tests, including Perft tests, also pass.

# 5. Individual Contribution — Andrew Lin

## 5.1 Tools

I used Java development tools and the Maven testing environment to implement and test the Threefold Repetition feature. I also used Git and GitHub for version control and collaboration with the group.

I used ChatGPT for implementation guidance, reviewing code structure, understanding integration requirements, and troubleshooting test failures.

## 5.2 What It Broke

The Threefold Repetition feature required careful position comparison because two positions can have identical piece placement but still be different under chess rules.

The implementation needed to account for the side to move, castling rights, and legally available en passant captures. Comparing only piece placement would incorrectly count some positions as repetitions.

Undo operations also required special attention. Removing a move must remove the corresponding position from the repetition history so that a new branch does not inherit incorrect occurrence counts.

The implementation addressed these concerns through `PositionKey.java` (lines 12–36) and `ThreefoldRepetitionRule.java` (lines 18–62).

## 5.3 Requests

I worked on implementing a Threefold Repetition rule that counts the initial position and subsequent positions along the current move history.

I also worked on position identity, including piece placement, side to move, castling rights, and en passant availability. Additional testing covered undo behavior, resetting the repetition history, and ensuring that illegal moves and Perft calculations do not affect tracked positions.

## 5.4 Review

My contribution implements the Threefold Repetition rule through the `ThreefoldRepetitionRule` class and the immutable `PositionKey` record.

The position key is defined in `PositionKey.java` (lines 12–36). It includes piece placement, side to move, castling rights, and an en passant target only when a legal en passant capture exists. It excludes half-move and full-move counters because they do not determine position identity for Threefold Repetition.

The `ThreefoldRepetitionRule` class (`ThreefoldRepetitionRule.java`, lines 18–62) tracks positions using a history and occurrence counts. When the current position occurs at least three times, the rule reports that a draw can be claimed. Undo removes the most recent position and updates its occurrence count, allowing a new move sequence to be evaluated independently.

The tests in `ThreefoldRepetitionRuleTest.java` (lines 19–105) cover third-occurrence detection, undo and branching, reset behavior, initialization, current-position claims, unusable en passant targets, and protection against Perft or illegal-move history pollution.

The feature reports a claimable draw without automatically ending the game.

# 5. Individual Contribution — Hsuan-Lu Yang

## 5.1 Tools

I used IntelliJ IDEA Community Edition 2025.2.1 for Java development, Temurin JDK 25 for compilation, and the Maven Wrapper for building and testing the project. I also used Git and GitHub for version control and collaboration.

I used ChatGPT for implementation guidance, reviewing code structure, understanding integration requirements, and troubleshooting test failures.

## 5.2 What It Broke

The main integration challenge was supporting multiple independent draw rules without placing rule-specific logic directly inside the Game class. The DrawRule interface and dependency injection kept the game logic separate from individual draw conditions.

The implementation also needed to maintain correct rule state after moves and undo operations. The halfmove clock had to be updated after each move and restored correctly during undo. FEN loading also needed to preserve the halfmove clock when draw rules were injected.

During development, I initially encountered test failures because I used an empty `Board` instead of the standard starting position in the integration tests. I corrected the test setup to use `BoardFactory.standard()`.

The relevant integration is in `Game.java` (lines 76–115 and 151–157) and `DrawRule.java` (lines 14–41).

## 5.3 Requests

I requested implementation guidance for designing a `DrawRule` interface that supports multiple independent draw conditions.

I also requested help integrating injected draw rules into the `Game` class, ensuring that rules receive notifications after successful moves and undo operations, and displaying claimable draw notifications through the existing view abstraction.

I emphasized that claimable draw conditions must not automatically terminate the game.

I further requested help preserving the FEN halfmove clock and initializing injected draw rules when loading a position from FEN.

## 5.4 Review

My contribution provides the integration foundation for the group's draw-rule feature.

The `DrawRule` interface (`DrawRule.java`, lines 14–41) separates draw detection strategies from the `Game` class. It defines operations for resetting rule state, updating state after moves, undoing the most recent update, and retrieving a claimable draw reason.

The `Game` class (`Game.java`, lines 76–115) accepts an injected list of rules and initializes them. It exposes `claimableDrawReason()` (lines 151–157), notifies rules after successful moves (lines 267–268), and notifies them after undo operations (lines 275–293).

I integrated both concrete draw rules into the application entry point (`Main.java`, lines 22–27). The controller (`GameController.java`, lines 130–135) displays the available draw reason through `BoardView.showMessage()` without changing the game's terminal status.

The integration tests in `GameDrawRuleTest.java` (lines 43–95) cover rule initialization, retrieval of a claimable draw reason, successful move notification, and undo notification.

The final full test suite passed with 134 tests, 0 failures, 0 errors, and 0 skipped tests.

# 5. Individual Contribution — Chen-Wei Fan

## 5.1 Tools

I used Java development tools and the Maven testing environment to implement and test the Fifty-Move Rule. I also used Git and GitHub for version control and collaboration with the group.

I used ChatGPT for implementation guidance, reviewing code structure, understanding integration requirements, and troubleshooting test failures.

## 5.2 What It Broke

The Fifty-Move Rule required accurate tracking of half-moves since the most recent pawn move or capture. The counter must reset after either event and must be restored correctly when a move is undone.

Another important consideration was rebuilding the counter from an existing game history. The implementation needed to identify the most recent pawn move or capture rather than simply counting every move in the history.

These requirements are handled in `FiftyMoveRule.java` (lines 14–77).

## 5.3 Requests

I worked on implementing the Fifty-Move Rule as a claimable draw condition. The rule needed to detect when 100 consecutive half-moves had occurred without a pawn move or capture.

I also worked on resetting the counter after pawn moves and captures, restoring previous counter values during undo, and rebuilding the counter from existing game history.

## 5.4 Review

My contribution implements the Fifty-Move Rule through the `FiftyMoveRule` class (`FiftyMoveRule.java`, lines 14–77).

The implementation maintains a halfmove clock and a stack of previous clock values. It resets the counter after a pawn move or capture, increments it after other moves, and restores the previous value when a move is undone.

The rule supports initialization from the game's existing halfmove clock and rebuilding its undo history from recorded moves. When the counter reaches 100, the rule reports that a draw can be claimed without automatically ending the game.

The tests in `FiftyMoveRuleTest.java` (lines 29–107) verify the 100-half-move threshold, pawn-move and capture resets, undo restoration, history reconstruction, and undo after resetting from existing history.

The implementation preserves the existing game behavior and supports the shared `DrawRule` integration.
