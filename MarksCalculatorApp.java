import javax.swing.*;
import java.awt.*;

public class MarksCalculatorApp extends JFrame {
    private JTextField[] subjectFields;
    private JLabel resultLabel, gradeLabel, percentageLabel;
    private JButton calculateButton, resetButton, exitButton;
    private JPanel mainPanel;

    public MarksCalculatorApp() {
        setTitle("📘 Marks & Grade Calculator");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Single light color background
        
        mainPanel = new JPanel();
        mainPanel.setBackground(new Color(240, 248, 255)); // Alice Blue
        mainPanel.setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("🎓 Marks & Grade Calculator 🎓", SwingConstants.CENTER);
        title.setFont(new Font("Verdana", Font.BOLD, 24));
        title.setForeground(new Color(25, 25, 112)); // Dark Blue
        mainPanel.add(title, BorderLayout.NORTH);

        // Center panel for subject inputs
        JPanel centerPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        centerPanel.setOpaque(false);

        int subjectCount = 5; // number of subjects
        subjectFields = new JTextField[subjectCount];

        for (int i = 0; i < subjectCount; i++) {
            JLabel label = new JLabel("Enter Subject " + (i + 1) + " Mark:");
            label.setForeground(Color.BLACK);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            centerPanel.add(label);

            subjectFields[i] = new JTextField();
            subjectFields[i].setFont(new Font("Segoe UI", Font.PLAIN, 16));
            centerPanel.add(subjectFields[i]);
        }

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Result area
        JPanel resultPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        resultPanel.setOpaque(false);

        resultLabel = new JLabel("Total Marks: ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resultLabel.setForeground(new Color(0, 128, 128)); // Teal
        resultPanel.add(resultLabel);

        percentageLabel = new JLabel("Average Percentage: ", SwingConstants.CENTER);
        percentageLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        percentageLabel.setForeground(new Color(199, 21, 133)); // Medium Violet Red
        resultPanel.add(percentageLabel);

        gradeLabel = new JLabel("Grade: ", SwingConstants.CENTER);
        gradeLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20)); // emoji supported
        gradeLabel.setForeground(new Color(139, 69, 19)); // Saddle Brown
        resultPanel.add(gradeLabel);

        mainPanel.add(resultPanel, BorderLayout.SOUTH);

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        calculateButton = new JButton("Calculate");
        calculateButton.setBackground(new Color(144, 238, 144)); // light green
        calculateButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        buttonPanel.add(calculateButton);

        resetButton = new JButton("Reset");
        resetButton.setBackground(new Color(255, 182, 193)); // light pink
        resetButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        buttonPanel.add(resetButton);

        exitButton = new JButton("Exit");
        exitButton.setBackground(new Color(255, 99, 71)); // tomato red
        exitButton.setForeground(Color.WHITE);
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        buttonPanel.add(exitButton);

        mainPanel.add(buttonPanel, BorderLayout.EAST);

        add(mainPanel);

        // Button actions
        calculateButton.addActionListener(e -> calculateResults());
        resetButton.addActionListener(e -> resetFields());
        exitButton.addActionListener(e -> System.exit(0));
    }

    private void calculateResults() {
        int totalMarks = 0;
        int subjects = subjectFields.length;

        for (JTextField field : subjectFields) {
            try {
                int marks = Integer.parseInt(field.getText().trim());
                if (marks < 0 || marks > 100) {
                    JOptionPane.showMessageDialog(this, "Enter marks between 0 and 100!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                totalMarks += marks;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid numbers for all subjects!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        double average = (double) totalMarks / subjects;
        String grade;

        if (average >= 90) grade = "A+ 🌟 Excellent!";
        else if (average >= 80) grade = "A ✅ Very Good";
        else if (average >= 70) grade = "B 👍 Good";
        else if (average >= 60) grade = "C 🙂 Average";
        else if (average >= 50) grade = "D 😐 Pass";
        else grade = "F ❌ Fail";

        resultLabel.setText("Total Marks: " + totalMarks);
        percentageLabel.setText("Average Percentage: " + String.format("%.2f", average) + "%");
        gradeLabel.setText("Grade: " + grade);
    }

    private void resetFields() {
        for (JTextField field : subjectFields) {
            field.setText("");
        }
        resultLabel.setText("Total Marks: ");
        percentageLabel.setText("Average Percentage: ");
        gradeLabel.setText("Grade: ");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MarksCalculatorApp app = new MarksCalculatorApp();
            app.setVisible(true);
        });
    }
}
