import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class NumberGuessingApp extends JFrame {
    private int number;
    private int attemptsLeft;
    private int roundsWon;
    private int totalRounds;
    private int lastGuess;
    private Random rand = new Random();

    private JLabel messageLabel, hintLabel, scoreLabel, attemptsLabel, lastGuessLabel;
    private JTextField guessField;
    private JButton guessButton, newRoundButton, exitButton, resetScoreButton;
    private JPanel mainPanel;

    public NumberGuessingApp() {
        // -----------------------------------------
        // 🎯 Window Setup
        // -----------------------------------------
        setTitle("🎲 Number Guessing Game 🎲");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // -----------------------------------------
        // 🌈 Main Panel
        // -----------------------------------------
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(30, 30, 60)); // dark blue background

        // -----------------------------------------
        // 🏷️ Title Label
        // -----------------------------------------
        messageLabel = new JLabel("I have chosen a number between 1 and 100. You have 7 attempts!", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        mainPanel.add(messageLabel, BorderLayout.NORTH);

        // -----------------------------------------
        // 🎮 Center Panel (Input + Hints)
        // -----------------------------------------
        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 60, 10, 60));

        // Input Row
        JPanel inputPanel = new JPanel();
        inputPanel.setOpaque(false);
        inputPanel.add(new JLabel("<html><font color='white' size='4'>Enter your guess:</font></html>"));

        guessField = new JTextField(10);
        guessField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        guessField.setHorizontalAlignment(SwingConstants.CENTER);
        inputPanel.add(guessField);

        guessButton = new JButton("🎯 Guess");
        styleButton(guessButton, new Color(255, 215, 0)); // gold
        inputPanel.add(guessButton);
        centerPanel.add(inputPanel);

        // Hint label
        hintLabel = new JLabel("Hint will appear here", SwingConstants.CENTER);
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        hintLabel.setForeground(new Color(255, 255, 180));
        centerPanel.add(hintLabel);

        // Last Guess
        lastGuessLabel = new JLabel("Last Guess: None", SwingConstants.CENTER);
        lastGuessLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lastGuessLabel.setForeground(new Color(173, 216, 230));
        centerPanel.add(lastGuessLabel);

        // Attempts + Score
        JPanel infoPanel = new JPanel(new GridLayout(1, 2));
        infoPanel.setOpaque(false);
        attemptsLabel = new JLabel("Attempts left: 7", SwingConstants.CENTER);
        attemptsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        attemptsLabel.setForeground(Color.WHITE);

        scoreLabel = new JLabel("Score: 0/0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        scoreLabel.setForeground(Color.WHITE);

        infoPanel.add(attemptsLabel);
        infoPanel.add(scoreLabel);
        centerPanel.add(infoPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // -----------------------------------------
        // 🧩 Bottom Panel (Buttons)
        // -----------------------------------------
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 100, 30, 100));

        newRoundButton = new JButton("🔁 New Round");
        resetScoreButton = new JButton("🧹 Reset Score");
        exitButton = new JButton("❌ Exit Game");

        styleButton(newRoundButton, new Color(50, 205, 50)); // green
        styleButton(resetScoreButton, new Color(186, 85, 211)); // violet
        styleButton(exitButton, new Color(220, 20, 60)); // red

        // Add buttons in 2x2 layout (one empty spot for spacing)
        buttonPanel.add(newRoundButton);
        buttonPanel.add(resetScoreButton);
        buttonPanel.add(exitButton);
        buttonPanel.add(new JLabel("")); // spacer

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // -----------------------------------------
        // 🎬 Initialize Game Logic
        // -----------------------------------------
        startNewRound();

        // -----------------------------------------
        // 🧠 Button Actions
        // -----------------------------------------
        guessButton.addActionListener(e -> checkGuess());
        newRoundButton.addActionListener(e -> startNewRound());
        resetScoreButton.addActionListener(e -> resetScore());
        exitButton.addActionListener(e -> System.exit(0));
    }

    // -----------------------------------------
    // 🎨 Button Styling
    // -----------------------------------------
    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(140, 40));
    }

    // -----------------------------------------
    // 🕹️ Game Logic
    // -----------------------------------------
    private void startNewRound() {
        number = rand.nextInt(100) + 1;
        attemptsLeft = 7;
        lastGuess = -1;
        guessField.setText("");
        messageLabel.setText("🎯 New round started! Guess the number (1–100)");
        attemptsLabel.setText("Attempts left: " + attemptsLeft);
        hintLabel.setText("Hint will appear here");
        lastGuessLabel.setText("Last Guess: None");
        totalRounds++;
        updateScore();
    }

    private void checkGuess() {
        if (attemptsLeft <= 0) {
            messageLabel.setText("❌ No attempts left! The number was " + number);
            return;
        }

        String text = guessField.getText();
        int guess;
        try {
            guess = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            messageLabel.setText("⚠️ Please enter a valid number!");
            return;
        }

        lastGuess = guess;
        lastGuessLabel.setText("Last Guess: " + lastGuess);
        attemptsLeft--;

        int diff = Math.abs(number - guess);
        if (guess == number) {
            messageLabel.setText("✅ Correct! The number was " + number);
            hintLabel.setText("🎉 Well done! Starting a new round...");
            roundsWon++;
            updateScore();

            Timer timer = new Timer(2000, e -> startNewRound());
            timer.setRepeats(false);
            timer.start();
        } else if (guess > number) {
            messageLabel.setText("📉 Too high! Try again.");
        } else {
            messageLabel.setText("📈 Too low! Try again.");
        }

        if (diff <= 5 && guess != number) {
            hintLabel.setText("🔥 Very close!");
        } else if (diff <= 10 && guess != number) {
            hintLabel.setText("💡 Getting warmer");
        } else if (guess != number) {
            hintLabel.setText("❄️ Far off...");
        }

        attemptsLabel.setText("Attempts left: " + attemptsLeft);
        if (attemptsLeft == 0 && guess != number) {
            messageLabel.setText("❌ Out of attempts! The number was " + number);
            hintLabel.setText("Try again in the next round!");
        }
    }

    private void updateScore() {
        scoreLabel.setText("Score: " + roundsWon + "/" + totalRounds);
    }

    private void resetScore() {
        roundsWon = 0;
        totalRounds = 0;
        updateScore();
        messageLabel.setText("🧹 Score has been reset. Start a new round!");
    }

    // -----------------------------------------
    // 🚀 Main Method
    // -----------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NumberGuessingApp app = new NumberGuessingApp();
            app.setVisible(true);
        });
    }
}
