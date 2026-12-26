# Number Guessing Game

A desktop number guessing game written in plain Java and Swing. Built as Task 2 for the Oasis Infobyte Java Development Internship.

## What you need

- **Java 17** or newer (JDK)
- A terminal (`cmd`, PowerShell, or your IDE's terminal)

That's it. There's no Maven, no database, and no external libraries to download—everything uses the standard JDK (`javax.swing` and `java.util.Random`).

Quick check:

```bash
java -version
javac -version
```

## How to run

```bash
cd Java-Task2-NumberGuessingGame
javac *.java
java GuessingGame
```

## How the game works

- Pick a difficulty: **Easy** (1–50, 10 attempts), **Medium** (1–100, 7 attempts, default), or **Hard** (1–200, 5 attempts).
- Type a whole number and click **Guess** (or press **Enter**).
- You get `Too High!`, `Too Low!`, or `Correct!`.
- If you run out of attempts, the game shows `You Lost!` and reveals the number.
- Non-numeric or out-of-range input shows a warning and does **not** use up an attempt.
- When a round ends, a **Play Again** button appears so you can start a fresh round.
- Every finished round is added to the **Score History** list at the bottom.

## What each file does

### `Difficulty.java`
An enum holding the three levels (`EASY`, `MEDIUM`, `HARD`). Each level stores its label, minimum and maximum number, and how many attempts you get. Keeping these values in one enum means both the game logic and the dropdown menu use the exact same numbers.

### `GameRound.java`
Handles all the rules for a single round, completely separate from the window code:
- Generates a random secret number inside the chosen difficulty range using `java.util.Random`.
- Tracks how many attempts have been used and whether the round is finished or won.
- Checks whether a guess is inside the valid range (`isInRange`).
- Compares a guess against the secret number (`submitGuess`) and returns `TOO_HIGH`, `TOO_LOW`, `CORRECT`, or `LOST`.

### `GuessingGame.java`
Builds the Swing window and connects user actions to `GameRound`:
- Draws the difficulty dropdown, range label, attempt counter, guess input, **Guess** button, feedback label, **Play Again** button, and score history list.
- Checks that input is a whole number and inside the allowed range before passing it to `GameRound`.
- Updates the screen after every guess, disables input when a round ends, and adds the result to the score history list.
- Contains the `main` method, which launches the window on the Swing event thread with `SwingUtilities.invokeLater`.
done
For the full design notes, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
