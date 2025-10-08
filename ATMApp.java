import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// ------------------------------------------
// 🏦 Bank Account class
// ------------------------------------------
class BankAccount {
    private double balance;

    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }

    public void resetBalance() {
        balance = 0;
    }
}

// ------------------------------------------
// 💳 ATM Interface class
// ------------------------------------------
public class ATMApp extends JFrame {
    private BankAccount account;
    private JLabel balanceLabel, messageLabel;
    private JTextField amountField;
    private JTextArea historyArea;
    private List<String> transactionHistory;

    public ATMApp() {
        account = new BankAccount(5000); // initial balance
        transactionHistory = new ArrayList<>();

        setTitle("🏦 ATM Machine");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ------------------------------------------
        // Main Panel Setup
        // ------------------------------------------
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(224, 255, 255)); // light cyan
        mainPanel.setLayout(new BorderLayout(15, 15));

        // ------------------------------------------
        // Title
        // ------------------------------------------
        JLabel title = new JLabel("💳 Welcome to ATM Machine 💳", SwingConstants.CENTER);
        title.setFont(new Font("Verdana", Font.BOLD, 24));
        title.setForeground(new Color(25, 25, 112));
        mainPanel.add(title, BorderLayout.NORTH);

        // ------------------------------------------
        // Center Panel (Amount + Buttons)
        // ------------------------------------------
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new GridLayout(3, 1, 15, 15));

        // Amount input
        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        amountPanel.setOpaque(false);

        JLabel amountLabel = new JLabel("Enter Amount: ");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        amountPanel.add(amountLabel);

        amountField = new JTextField(15);
        amountField.setFont(new Font("Arial", Font.PLAIN, 16));
        amountPanel.add(amountField);

        centerPanel.add(amountPanel);

        // ------------------------------------------
        // Button panel in a 2×2 grid
        // ------------------------------------------
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 15, 15)); // 2 rows, 2 columns, equal spacing
        buttonPanel.setOpaque(false);

        JButton withdrawButton = new JButton("Withdraw 💸");
        JButton depositButton = new JButton("Deposit 💰");
        JButton checkBalanceButton = new JButton("Check Balance 🏦");
        JButton resetButton = new JButton("Reset Balance ❌");

        // Apply same gray style to all buttons
        styleButton(withdrawButton);
        styleButton(depositButton);
        styleButton(checkBalanceButton);
        styleButton(resetButton);

        // Add buttons in grid order
        buttonPanel.add(withdrawButton);
        buttonPanel.add(depositButton);
        buttonPanel.add(checkBalanceButton);
        buttonPanel.add(resetButton);

        centerPanel.add(buttonPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ------------------------------------------
        // Bottom Panel (messages + transaction history)
        // ------------------------------------------
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setOpaque(false);

        balanceLabel = new JLabel("Available Balance: ₹" + account.getBalance(), SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 18));
        balanceLabel.setForeground(new Color(0, 100, 0));
        bottomPanel.add(balanceLabel, BorderLayout.NORTH);

        messageLabel = new JLabel("Welcome! Please select a transaction.", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        messageLabel.setForeground(Color.DARK_GRAY);
        bottomPanel.add(messageLabel, BorderLayout.CENTER);

        historyArea = new JTextArea(5, 20);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        bottomPanel.add(scrollPane, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // ------------------------------------------
        // Button Actions
        // ------------------------------------------
        withdrawButton.addActionListener(e -> withdrawAction());
        depositButton.addActionListener(e -> depositAction());
        checkBalanceButton.addActionListener(e -> checkBalanceAction());
        resetButton.addActionListener(e -> resetBalanceAction());
    }

    // ------------------------------------------
    // Style Button - Consistent Gray Theme
    // ------------------------------------------
    private void styleButton(JButton button) {
        button.setBackground(new Color(200, 200, 200)); // uniform gray
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
    }

    // ------------------------------------------
    // Button Action Methods
    // ------------------------------------------
    private void withdrawAction() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (account.withdraw(amount)) {
                messageLabel.setText("✅ Withdrawal of ₹" + amount + " successful.");
                updateBalance();
                addTransaction("Withdrawn: ₹" + amount);
            } else {
                messageLabel.setText("❌ Insufficient balance or invalid amount.");
            }
        } catch (NumberFormatException ex) {
            messageLabel.setText("⚠️ Enter a valid amount.");
        }
        amountField.setText("");
    }

    private void depositAction() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount > 0) {
                account.deposit(amount);
                messageLabel.setText("✅ Deposit of ₹" + amount + " successful.");
                updateBalance();
                addTransaction("Deposited: ₹" + amount);
            } else {
                messageLabel.setText("⚠️ Enter a positive amount.");
            }
        } catch (NumberFormatException ex) {
            messageLabel.setText("⚠️ Enter a valid amount.");
        }
        amountField.setText("");
    }

    private void checkBalanceAction() {
        messageLabel.setText("📊 Your balance is ₹" + account.getBalance());
        addTransaction("Checked Balance: ₹" + account.getBalance());
    }

    private void resetBalanceAction() {
        account.resetBalance();
        messageLabel.setText("⚠️ Balance has been reset to ₹0.");
        updateBalance();
        addTransaction("Balance Reset to ₹0");
    }

    // ------------------------------------------
    // Utility Methods
    // ------------------------------------------
    private void updateBalance() {
        balanceLabel.setText("Available Balance: ₹" + account.getBalance());
    }

    private void addTransaction(String entry) {
        transactionHistory.add(entry);
        historyArea.setText("");
        for (String record : transactionHistory) {
            historyArea.append(record + "\n");
        }
    }

    // ------------------------------------------
    // Main Method
    // ------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ATMApp atm = new ATMApp();
            atm.setVisible(true);
        });
    }
}
