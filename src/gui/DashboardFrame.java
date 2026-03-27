package gui;

import model.User;
import service.AccountService;
import service.AuthService;
import util.PinUtil;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private User currentUser;

    private JLabel welcomeLabel;
    private JLabel balanceLabel;
    private JLabel statusLabel;

    private JTextField amountField;
    private JPasswordField pinField;

    private JPasswordField newPinField;
    private JPasswordField confirmNewPinField;

    public DashboardFrame(User u) {
        this.currentUser = u;

        setTitle("ATM Simulator - Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(860, 560));
        setLayout(new BorderLayout(12, 12));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));

        welcomeLabel = new JLabel();
        welcomeLabel.setFont(welcomeLabel.getFont().deriveFont(Font.BOLD, 22f));
        balanceLabel = new JLabel();
        balanceLabel.setFont(balanceLabel.getFont().deriveFont(Font.BOLD, 18f));

        header.add(welcomeLabel);
        header.add(balanceLabel);
        add(header, BorderLayout.NORTH);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        GridBagConstraints mc = new GridBagConstraints();
        mc.insets = new Insets(12, 12, 12, 12);
        mc.fill = GridBagConstraints.HORIZONTAL;
        mc.weightx = 1;

        JPanel txPanel = new JPanel(new GridBagLayout());
        txPanel.setBorder(BorderFactory.createTitledBorder("Transactions"));
        GridBagConstraints t = new GridBagConstraints();
        t.insets = new Insets(8, 8, 8, 8);
        t.fill = GridBagConstraints.HORIZONTAL;

        // Amount
        t.gridx = 0;
        t.gridy = 0;
        txPanel.add(new JLabel("Amount:"), t);

        t.gridx = 1;
        amountField = new JTextField(20);
        PlaceholderUtil.setPlaceholder(amountField, "Amount (e.g. 50.00)");
        txPanel.add(amountField, t);

        // PIN confirmation
        t.gridx = 0;
        t.gridy = 1;
        txPanel.add(new JLabel("PIN (confirm):"), t);

        t.gridx = 1;
        pinField = new JPasswordField(20);
        PlaceholderUtil.setPlaceholder(pinField, "4-digit PIN");
        txPanel.add(pinField, t);

        JPanel txButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JButton depositBtn = new JButton("Deposit");
        JButton withdrawBtn = new JButton("Withdraw");
        txButtons.add(depositBtn);
        txButtons.add(withdrawBtn);

        t.gridx = 0;
        t.gridy = 2;
        t.gridwidth = 2;
        txPanel.add(txButtons, t);

        JPanel changePinPanel = new JPanel(new GridBagLayout());
        changePinPanel.setBorder(BorderFactory.createTitledBorder("Change PIN (simulation)"));
        GridBagConstraints cp = new GridBagConstraints();
        cp.insets = new Insets(8, 8, 8, 8);
        cp.fill = GridBagConstraints.HORIZONTAL;

        cp.gridx = 0;
        cp.gridy = 0;
        changePinPanel.add(new JLabel("New PIN:"), cp);

        cp.gridx = 1;
        newPinField = new JPasswordField(20);
        PlaceholderUtil.setPlaceholder(newPinField, "New 4-digit PIN");
        changePinPanel.add(newPinField, cp);

        cp.gridx = 0;
        cp.gridy = 1;
        changePinPanel.add(new JLabel("Confirm PIN:"), cp);

        cp.gridx = 1;
        confirmNewPinField = new JPasswordField(20);
        PlaceholderUtil.setPlaceholder(confirmNewPinField, "Confirm New PIN");
        changePinPanel.add(confirmNewPinField, cp);

        JPanel cpButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JButton changePinBtn = new JButton("Update PIN");
        cpButtons.add(changePinBtn);

        cp.gridx = 0;
        cp.gridy = 2;
        cp.gridwidth = 2;
        changePinPanel.add(cpButtons, cp);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(40, 80, 180));

        mc.gridx = 0;
        mc.gridy = 0;
        main.add(txPanel, mc);

        mc.gridy = 1;
        main.add(changePinPanel, mc);

        mc.gridy = 2;
        mc.weighty = 0;
        main.add(statusLabel, mc);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JButton logoutBtn = new JButton("Logout");
        bottom.add(logoutBtn);

        add(main, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        depositBtn.addActionListener(e -> handleDeposit());
        withdrawBtn.addActionListener(e -> handleWithdraw());
        changePinBtn.addActionListener(e -> handleChangePin());

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        refreshUser();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void refreshUser() {
        if (currentUser == null) return;

        User fresh = AuthService.getUserById(currentUser.id);
        if (fresh != null) currentUser = fresh;

        welcomeLabel.setText("Welcome, " + currentUser.username);
        balanceLabel.setText("Current Balance: " + String.format("%.2f", currentUser.balance));
    }

    private void handleDeposit() {
        String amountText = amountField.getText().trim();
        String pinText = pinField.getText().trim();

        Double amount = parseAmount(amountText);
        if (amount == null) {
            statusLabel.setText("Enter a valid positive amount for deposit.");
            return;
        }
        if (!PinUtil.valid(pinText)) {
            statusLabel.setText("Enter a valid 4-digit PIN to confirm the deposit.");
            return;
        }

        boolean ok = AccountService.deposit(currentUser, amount, pinText);
        if (ok) {
            statusLabel.setText("Deposit successful.");
            PlaceholderUtil.resetToPlaceholder(amountField);
            PlaceholderUtil.resetToPlaceholder(pinField);
            refreshUser();
        } else {
            statusLabel.setText("Deposit rejected (wrong PIN or invalid amount).");
        }
    }

    private void handleWithdraw() {
        String amountText = amountField.getText().trim();
        String pinText = pinField.getText().trim();

        Double amount = parseAmount(amountText);
        if (amount == null) {
            statusLabel.setText("Enter a valid positive amount for withdrawal.");
            return;
        }
        if (!PinUtil.valid(pinText)) {
            statusLabel.setText("Enter a valid 4-digit PIN to confirm the withdrawal.");
            return;
        }

        boolean ok = AccountService.withdraw(currentUser, amount, pinText);
        if (ok) {
            statusLabel.setText("Withdrawal successful.");
            PlaceholderUtil.resetToPlaceholder(amountField);
            PlaceholderUtil.resetToPlaceholder(pinField);
            refreshUser();
        } else {
            statusLabel.setText("Withdrawal rejected (wrong PIN or insufficient balance).");
        }
    }

    private void handleChangePin() {
        String newPinText = newPinField.getText().trim();
        String confirmPinText = confirmNewPinField.getText().trim();

        if (!PinUtil.valid(newPinText)) {
            statusLabel.setText("New PIN must be exactly 4 digits.");
            return;
        }
        if (!newPinText.equals(confirmPinText)) {
            statusLabel.setText("PIN confirmation does not match.");
            return;
        }

        boolean ok = AccountService.changePin(currentUser, newPinText);
        if (ok) {
            statusLabel.setText("PIN updated successfully.");
            PlaceholderUtil.resetToPlaceholder(newPinField);
            PlaceholderUtil.resetToPlaceholder(confirmNewPinField);
            refreshUser();
        } else {
            statusLabel.setText("Could not update PIN.");
        }
    }

    private static Double parseAmount(String amountText) {
        try {
            double v = Double.parseDouble(amountText);
            if (v <= 0) return null;
            return v;
        } catch (Exception e) {
            return null;
        }
    }
}