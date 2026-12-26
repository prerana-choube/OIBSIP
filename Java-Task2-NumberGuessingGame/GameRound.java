import java.util.Random;

/**
 * Holds the state and comparison logic for a single round of the game.
 */
public class GameRound {
    public enum GuessResult {
        TOO_HIGH,
        TOO_LOW,
        CORRECT,
        LOST
    }

    private final Difficulty difficulty;
    private final int secretNumber;
    private int attemptsUsed;
    private boolean finished;
    private boolean won;

    public GameRound(Difficulty difficulty, Random random) {
        this.difficulty = difficulty;
        int span = difficulty.getMax() - difficulty.getMin() + 1;
        this.secretNumber = difficulty.getMin() + random.nextInt(span);
        this.attemptsUsed = 0;
        this.finished = false;
        this.won = false;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getSecretNumber() {
        return secretNumber;
    }

    public int getAttemptsUsed() {
        return attemptsUsed;
    }

    public int getMaxAttempts() {
        return difficulty.getMaxAttempts();
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isInRange(int guess) {
        return guess >= difficulty.getMin() && guess <= difficulty.getMax();
    }

    public GuessResult submitGuess(int guess) {
        if (finished) {
            return won ? GuessResult.CORRECT : GuessResult.LOST;
        }

        attemptsUsed++;

        if (guess == secretNumber) {
            finished = true;
            won = true;
            return GuessResult.CORRECT;
        }

        if (attemptsUsed >= difficulty.getMaxAttempts()) {
            finished = true;
            won = false;
            return GuessResult.LOST;
        }

        return guess > secretNumber ? GuessResult.TOO_HIGH : GuessResult.TOO_LOW;
    }
}
