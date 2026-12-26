import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Swing window for the Number Guessing Game.
 */
public class GuessingGame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FONT_FEEDBACK = new Font("SansSerif", Font.BOLD, 16);

    private final Random random = new Random();
    private GameRound currentRound;
    private int roundNumber = 0;

    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
    private final JLabel rangeLabel = new JLabel();
    private final JLabel attemptLabel = new JLabel();
    private final JTextField guessField = new JTextField(12);
    private final JButton guessButton = new JButton("Guess");
    private final JLabel feedbackLabel = new JLabel("Enter a number and click Guess.", SwingConstants.CENTER);
    private final JButton playAgainButton = new JButton("Play Again");
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();

    public GuessingGame() {
        setTitle("Number Guessing Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(480, 460));
        setSize(520, 500);
        setLocationRelativeTo(null);

        buildUi();

        difficultyBox.setSelectedItem(Difficulty.MEDIUM);
        difficultyBox.addActionListener(e -> startNewRound());
        guessButton.addActionListener(e -> handleGuess());
        playAgainButton.addActionListener(e -> startNewRound());
        getRootPane().setDefaultButton(guessButton);

        startNewRound();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // Top: title + difficulty selector
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        JLabel titleLabel = new JLabel("Number Guessing Game", SwingConstants.CENTER);
        titleLabel.setFont(FONT_TITLE);
        topPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel difficultyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        JLabel diffLabel = new JLabel("Difficulty:");
        diffLabel.setFont(FONT_BOLD);
        difficultyBox.setFont(FONT_BODY);
        difficultyPanel.add(diffLabel);
        difficultyPanel.add(difficultyBox);
        topPanel.add(difficultyPanel, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Center: guess controls, attempt counter, feedback, Play Again
        JPanel gamePanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        rangeLabel.setFont(FONT_BODY);
        rangeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        gamePanel.add(rangeLabel, gbc);

        attemptLabel.setFont(FONT_BOLD);
        attemptLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        gamePanel.add(attemptLabel, gbc);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        guessField.setFont(FONT_BODY);
        guessButton.setFont(FONT_BOLD);
        inputPanel.add(guessField);
        inputPanel.add(guessButton);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        gamePanel.add(inputPanel, gbc);

        feedbackLabel.setFont(FONT_FEEDBACK);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        gamePanel.add(feedbackLabel, gbc);

        JPanel playAgainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        playAgainButton.setFont(FONT_BOLD);
        playAgainButton.setVisible(false);
        playAgainPanel.add(playAgainButton);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        gamePanel.add(playAgainPanel, gbc);

        root.add(gamePanel, BorderLayout.CENTER);

        // Bottom: score history
        JPanel historyPanel = new JPanel(new BorderLayout(0, 6));
        JLabel historyTitle = new JLabel("Score History");
        historyTitle.setFont(FONT_BOLD);
        historyPanel.add(historyTitle, BorderLayout.NORTH);

        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(FONT_BODY);
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(0, 130));
        historyPanel.add(scrollPane, BorderLayout.CENTER);

        root.add(historyPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void startNewRound() {
        Difficulty difficulty = (Difficulty) difficultyBox.getSelectedItem();
        if (difficulty == null) {
            difficulty = Difficulty.MEDIUM;
        }

        roundNumber++;
        currentRound = new GameRound(difficulty, random);

        rangeLabel.setText("Guess a number between " + difficulty.getMin() + " and " + difficulty.getMax());
        updateAttemptLabel();
        feedbackLabel.setText("Round " + roundNumber + " — make your first guess!");
        feedbackLabel.setForeground(Color.DARK_GRAY);

        guessField.setText("");
        guessField.setEnabled(true);
        guessButton.setEnabled(true);
        playAgainButton.setVisible(false);
        guessField.requestFocusInWindow();
    }

    private void handleGuess() {
        if (currentRound.isFinished()) {
            return;
        }

        String text = guessField.getText().trim();
        int guess;
        try {
            guess = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            feedbackLabel.setText("Please enter a valid whole number.");
            feedbackLabel.setForeground(new Color(180, 40, 40));
            guessField.requestFocusInWindow();
            return;
        }

        Difficulty diff = currentRound.getDifficulty();
        if (!currentRound.isInRange(guess)) {
            feedbackLabel.setText("Enter a number between " + diff.getMin() + " and " + diff.getMax() + ".");
            feedbackLabel.setForeground(new Color(180, 40, 40));
            guessField.requestFocusInWindow();
            return;
        }

        GameRound.GuessResult result = currentRound.submitGuess(guess);
        updateAttemptLabel();

        switch (result) {
            case TOO_HIGH -> {
                feedbackLabel.setText("Too High!");
                feedbackLabel.setForeground(new Color(190, 90, 0));
                guessField.selectAll();
                guessField.requestFocusInWindow();
            }
            case TOO_LOW -> {
                feedbackLabel.setText("Too Low!");
                feedbackLabel.setForeground(new Color(30, 90, 180));
                guessField.selectAll();
                guessField.requestFocusInWindow();
            }
            case CORRECT -> {
                feedbackLabel.setText("Correct!");
                feedbackLabel.setForeground(new Color(20, 130, 60));
                finishRound("Round " + roundNumber + " — guessed in "
                        + currentRound.getAttemptsUsed() + " "
                        + (currentRound.getAttemptsUsed() == 1 ? "attempt" : "attempts"));
            }
            case LOST -> {
                feedbackLabel.setText("You Lost! The number was " + currentRound.getSecretNumber() + ".");
                feedbackLabel.setForeground(new Color(180, 30, 30));
                finishRound("Round " + roundNumber + " — lost after "
                        + currentRound.getAttemptsUsed() + " attempts");
            }
        }
    }

    private void finishRound(String summary) {
        guessField.setEnabled(false);
        guessButton.setEnabled(false);
        playAgainButton.setVisible(true);
        historyModel.add(0, summary);
    }

    private void updateAttemptLabel() {
        attemptLabel.setText("Attempt " + currentRound.getAttemptsUsed() + " of " + currentRound.getMaxAttempts());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GuessingGame game = new GuessingGame();
            game.setVisible(true);
        });
    }
}
