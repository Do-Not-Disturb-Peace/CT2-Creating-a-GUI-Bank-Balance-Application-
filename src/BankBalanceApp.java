import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BankBalanceApp extends JFrame implements ActionListener {

    private JTextField startBalanceField;
    private JTextField amountField;
    private JLabel balanceLabel;
    private JTextArea messageArea;

    private JButton createAccountButton;
    private JButton showBalanceButton;
    private JButton depositButton;
    private JButton withdrawButton;
    private JButton exitButton;

    private BankAccount account;

    public BankBalanceApp() {
        super("GUI Bank Balance Application");

        // BorderLayout keeps it simple: top inputs, center display, bottom buttons.
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Inputs"));

        inputPanel.add(new JLabel("Starting Balance:"));
        startBalanceField = new JTextField();
        inputPanel.add(startBalanceField);

        inputPanel.add(new JLabel("Deposit/Withdraw Amount:"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        JPanel displayPanel = new JPanel(new BorderLayout(8, 8));
        displayPanel.setBorder(BorderFactory.createTitledBorder("Account Display"));

        balanceLabel = new JLabel("Balance: $0.00");
        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        displayPanel.add(balanceLabel, BorderLayout.NORTH);

        messageArea = new JTextArea(6, 30);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        displayPanel.add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 8, 8));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        createAccountButton = new JButton("Create");
        showBalanceButton = new JButton("Show");
        depositButton = new JButton("Deposit");
        withdrawButton = new JButton("Withdraw");
        exitButton = new JButton("Exit");

        // Need these so the buttons can trigger actions.
        createAccountButton.addActionListener(this);
        showBalanceButton.addActionListener(this);
        depositButton.addActionListener(this);
        withdrawButton.addActionListener(this);
        exitButton.addActionListener(this);

        buttonPanel.add(createAccountButton);
        buttonPanel.add(showBalanceButton);
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(exitButton);

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(displayPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        // Force the Exit button so we can show final balance first.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(650, 350);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == createAccountButton) {
            try {
                // Left simple on purpose: students usually type it straight in.
                double startBal = Double.parseDouble(startBalanceField.getText());
                account = new BankAccount(startBal);

                balanceLabel.setText("Balance: " + String.format("$%.2f", account.getBalance()));
                messageArea.append("Created account. Starting balance: "
                        + String.format("$%.2f", account.getBalance()) + "\n");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Could not create account. Make sure starting balance is a valid number (ex: 100.00).",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        else if (e.getSource() == showBalanceButton) {
            if (account == null) {
                JOptionPane.showMessageDialog(this, "Create the account first.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Requirement: display balance in the panel when the button is clicked.
            balanceLabel.setText("Balance: " + String.format("$%.2f", account.getBalance()));
            messageArea.append("Displayed balance: " + String.format("$%.2f", account.getBalance()) + "\n");
        }

        else if (e.getSource() == depositButton) {
            if (account == null) {
                JOptionPane.showMessageDialog(this, "Create the account first.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double amt = Double.parseDouble(amountField.getText()); // not trimming is fine
                account.deposit(amt);

                balanceLabel.setText("Balance: " + String.format("$%.2f", account.getBalance()));
                messageArea.append("Deposited " + String.format("$%.2f", amt)
                        + " | New balance: " + String.format("$%.2f", account.getBalance()) + "\n");

                amountField.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid deposit number.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        else if (e.getSource() == withdrawButton) {
            if (account == null) {
                JOptionPane.showMessageDialog(this, "Create the account first.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                double amt = Double.parseDouble(amountField.getText());
                account.withdraw(amt);

                balanceLabel.setText("Balance: " + String.format("$%.2f", account.getBalance()));
                messageArea.append("Withdrew " + String.format("$%.2f", amt)
                        + " | New balance: " + String.format("$%.2f", account.getBalance()) + "\n");

                amountField.setText("");

            } catch (Exception ex) {
                // Slightly less detailed on purpose; still correct and readable.
                JOptionPane.showMessageDialog(this, "Withdrawal failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        else if (e.getSource() == exitButton) {
            if (account == null) {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "No account was created. Exit anyway?",
                        "Exit",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    dispose();
                    System.exit(0);
                }
                return;
            }

            // Requirement: show final balance before exiting.
            JOptionPane.showMessageDialog(
                    this,
                    "Final balance: " + String.format("$%.2f", account.getBalance()),
                    "Final Balance",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dispose();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BankBalanceApp::new);
    }
}
