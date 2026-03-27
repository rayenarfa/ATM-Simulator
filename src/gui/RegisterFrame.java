package gui;

import service.AuthService;
import util.PinUtil;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    public RegisterFrame() {
        setTitle("ATM Simulator - Register");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(720, 480));
        setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Create Account");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        content.add(title, c);

        c.gridwidth = 1;

        c.gridy = 1;
        c.gridx = 0;
        content.add(new JLabel("Username:"), c);
        c.gridx = 1;
        JTextField usernameField = new JTextField(20);
        PlaceholderUtil.setPlaceholder(usernameField, "Enter username");
        content.add(usernameField, c);

        c.gridy = 2;
        c.gridx = 0;
        content.add(new JLabel("Password:"), c);
        c.gridx = 1;
        JPasswordField passwordField = new JPasswordField(20);
        PlaceholderUtil.setPlaceholder(passwordField, "Password");
        content.add(passwordField, c);

        c.gridy = 3;
        c.gridx = 0;
        content.add(new JLabel("PIN:"), c);
        c.gridx = 1;
        JPasswordField pinField = new JPasswordField(20);
        PlaceholderUtil.setPlaceholder(pinField, "4-digit PIN");
        content.add(pinField, c);

        c.gridy = 4;
        c.gridx = 0;
        content.add(new JLabel("Confirm PIN:"), c);
        c.gridx = 1;
        JPasswordField confirmPinField = new JPasswordField(20);
        PlaceholderUtil.setPlaceholder(confirmPinField, "Confirm PIN");
        content.add(confirmPinField, c);

        JLabel statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(180, 40, 40));
        c.gridy = 5;
        c.gridx = 0;
        c.gridwidth = 2;
        content.add(statusLabel, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JButton createBtn = new JButton("Create");
        JButton backBtn = new JButton("Back to Login");
        buttons.add(backBtn);
        buttons.add(createBtn);

        add(content, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        createBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            boolean usernameIsPlaceholder = Boolean.TRUE.equals(usernameField.getClientProperty("isPlaceholderActive"));
            boolean passwordIsPlaceholder = Boolean.TRUE.equals(passwordField.getClientProperty("isPlaceholderActive"));
            boolean pinIsPlaceholder = Boolean.TRUE.equals(pinField.getClientProperty("isPlaceholderActive"));
            boolean confirmPinIsPlaceholder = Boolean.TRUE.equals(confirmPinField.getClientProperty("isPlaceholderActive"));
            if (usernameIsPlaceholder || passwordIsPlaceholder || pinIsPlaceholder || confirmPinIsPlaceholder ||
                username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please fill all fields.");
                return;
            }

            String pin = pinField.getText().trim();
            String confirmPin = confirmPinField.getText().trim();
            if (!PinUtil.valid(pin)) {
                statusLabel.setText("PIN must be exactly 4 digits.");
                return;
            }
            if (!pin.equals(confirmPin)) {
                statusLabel.setText("PIN confirmation does not match.");
                return;
            }

            boolean ok = AuthService.register(username, password, pin);
            if (ok) {
                statusLabel.setText(" ");
                dispose();
                new LoginFrame();
            } else {
                statusLabel.setText("Could not create account (username may already exist).");
            }
        });

        backBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}