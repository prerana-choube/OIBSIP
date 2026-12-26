# Number Guessing Game: PRD and Architecture

Build brief for Antigravity · 25 December 2026

## 1. Product overview

A desktop game where the computer picks a secret number and the player guesses it using higher or lower hints, within a limited number of attempts.

**Out of scope:** database, logins, online leaderboard, saving scores after the app closes.

## 2. Functional requirements

| ID | Feature | Acceptance criteria |
| --- | --- | --- |
| F1 | Random number | A new number within the difficulty range at the start of each round. |
| F2 | Guess input | Text field and Guess button. |
| F3 | Feedback | Shows “Too High!”, “Too Low!” or “Correct!”. |
| F4 | Attempt counter | Always visible, for example “Attempt 3 of 7”. |
| F5 | Attempt limit | On the last wrong guess, shows “You Lost!” and reveals the number. Input is disabled. |
| F6 | Play Again | Button appears when a round ends and starts a new round. |
| F7 | Score history | “Round X — guessed in Y attempts”, or “Round X — lost after Y attempts”. |
| F8 | Difficulty | Easy, Medium (default) or Hard. |

| Difficulty | Range | Attempts |
| --- | --- | --- |
| Easy | 1–50 | 10 |
| Medium | 1–100 | 7 |
| Hard | 1–200 | 5 |

**Input rule:** non-numeric or out-of-range input shows a message and does not use up an attempt.

## 3. UI design

One simple Swing window with a difficulty selector, guess field, Guess button, feedback message, attempt counter, score list and Play Again button.

## 4. Tech stack

Java, Swing and `java.util.Random`. No external libraries.

## 5. Architecture

Three files, with the game logic kept apart from the window.

| File | Responsibility |
| --- | --- |
| `Difficulty.java` | Range and attempt limit for each level |
| `GameRound.java` | Secret number, attempt count and guess comparison |
| `GuessingGame.java` | Swing window, events, score list and `main` method |

**Flow:** player enters a guess → the window checks it → GameRound compares it → the window shows the result and, when the round ends, adds it to the score list.

## 6. Build plan for Antigravity

1. Game logic and difficulty levels.
2. Swing window with guessing, feedback and attempt limit.
3. Play Again and score history.

**Kickoff prompt:**

> Read this document and build the game in the three phases in section 6. Implement only the listed features. Do not add libraries or extras. Keep the code simple enough for a student to explain.

**Done when:** F1 to F8 pass a manual check and the game runs with `javac *.java` followed by `java GuessingGame`.
