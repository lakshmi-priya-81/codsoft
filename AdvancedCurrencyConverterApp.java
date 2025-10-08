import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class AdvancedCurrencyConverterApp extends JFrame {
    private JComboBox<String> baseCurrencyBox, targetCurrencyBox;
    private JTextField amountField;
    private JLabel resultLabel;
    private JTextArea historyArea;
    private Map<String, Double> rates;
    private boolean darkMode = false;

    public AdvancedCurrencyConverterApp() {
        setTitle("💱 Advanced Currency Converter 💱");
        setSize(750, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 🌈 Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(173, 216, 230)); // light blue default

        // 🌟 Title
        JLabel titleLabel = new JLabel("🌍 Currency Converter", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 28));
        titleLabel.setForeground(new Color(25, 25, 112));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 💱 Center Panel
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new GridLayout(6, 2, 15, 15));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        String[] currencies = {"USD - Dollar", "EUR - Euro", "INR - Rupee", "GBP - Pound", "JPY - Yen"};
        baseCurrencyBox = new JComboBox<>(currencies);
        targetCurrencyBox = new JComboBox<>(currencies);

        // Default selection
        baseCurrencyBox.setSelectedIndex(0);
        targetCurrencyBox.setSelectedIndex(2);

        amountField = new JTextField();
        amountField.setFont(new Font("Arial", Font.PLAIN, 16));

        centerPanel.add(createLabel("From Currency:"));
        centerPanel.add(baseCurrencyBox);
        centerPanel.add(createLabel("To Currency:"));
        centerPanel.add(targetCurrencyBox);
        centerPanel.add(createLabel("Enter Amount:"));
        centerPanel.add(amountField);

        // Buttons
        JButton convertButton = new JButton("🔄 Convert");
        styleButton(convertButton, new Color(0, 128, 0), Color.WHITE);

        JButton resetButton = new JButton("♻️ Reset");
        styleButton(resetButton, new Color(220, 20, 60), Color.WHITE);

        JButton copyButton = new JButton("📋 Copy Result");
        styleButton(copyButton, new Color(255, 140, 0), Color.WHITE);

        JButton toggleModeButton = new JButton("🌙 Toggle Dark Mode");
        styleButton(toggleModeButton, new Color(75, 0, 130), Color.WHITE);

        centerPanel.add(convertButton);
        centerPanel.add(resetButton);
        centerPanel.add(copyButton);
        centerPanel.add(toggleModeButton);

        // 🧾 Result Label
        resultLabel = new JLabel("Converted Amount: ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 18));
        resultLabel.setForeground(new Color(0, 0, 128));

        // 🧮 History Area
        historyArea = new JTextArea(5, 20);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        historyArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(historyArea);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(resultLabel, BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Initialize static rates
        initializeRates();

        // Action Listeners
        convertButton.addActionListener(e -> convertCurrency());
        resetButton.addActionListener(e -> resetForm());
        copyButton.addActionListener(e -> copyResult());
        toggleModeButton.addActionListener(e -> toggleDarkMode(mainPanel, centerPanel, bottomPanel));

        // Real-time input validation
        amountField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validateInput(); }
            public void removeUpdate(DocumentEvent e) { validateInput(); }
            public void changedUpdate(DocumentEvent e) { validateInput(); }
        });
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(new Color(25, 25, 112));
        return label;
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setBackground(bg);
        button.setForeground(fg);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void initializeRates() {
        rates = new HashMap<>();
        rates.put("USD", 1.0);
        rates.put("EUR", 0.93);
        rates.put("INR", 83.2);
        rates.put("GBP", 0.79);
        rates.put("JPY", 156.7);
    }

    private void convertCurrency() {
        try {
            String base = ((String) baseCurrencyBox.getSelectedItem()).split(" ")[0];
            String target = ((String) targetCurrencyBox.getSelectedItem()).split(" ")[0];
            double amount = Double.parseDouble(amountField.getText().trim());

            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a positive amount!", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double convertedAmount = (amount / rates.get(base)) * rates.get(target);
            String resultText = String.format("Converted Amount: %.2f %s", convertedAmount, target);
            resultLabel.setText(resultText);
            historyArea.append(base + " ➜ " + target + " : " + amount + " ➜ " + String.format("%.2f", convertedAmount) + "\n");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        amountField.setText("");
        resultLabel.setText("Converted Amount: ");
        historyArea.setText("");
        baseCurrencyBox.setSelectedIndex(0);
        targetCurrencyBox.setSelectedIndex(2);
    }

    private void copyResult() {
        String result = resultLabel.getText().replace("Converted Amount: ", "").trim();
        StringSelection selection = new StringSelection(result);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);
        JOptionPane.showMessageDialog(this, "Result copied to clipboard!");
    }

    private void toggleDarkMode(JPanel main, JPanel center, JPanel bottom) {
        darkMode = !darkMode;
        Color bg = darkMode ? Color.DARK_GRAY : new Color(173, 216, 230);
        Color fg = darkMode ? Color.WHITE : new Color(25, 25, 112);

        main.setBackground(bg);
        center.setBackground(bg);
        bottom.setBackground(bg);
        resultLabel.setForeground(fg);
        historyArea.setForeground(fg);
        historyArea.setBackground(darkMode ? Color.GRAY : Color.WHITE);

        for (Component comp : center.getComponents()) {
            if (comp instanceof JLabel) comp.setForeground(fg);
        }
    }

    private void validateInput() {
        String text = amountField.getText();
        if (!text.matches("\\d*(\\.\\d*)?")) {
            amountField.setForeground(Color.RED);
        } else {
            amountField.setForeground(Color.BLACK);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AdvancedCurrencyConverterApp app = new AdvancedCurrencyConverterApp();
            app.setVisible(true);
        });
    }
}
