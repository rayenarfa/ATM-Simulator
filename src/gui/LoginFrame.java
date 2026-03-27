package gui;

import db.Database;
import model.User;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginFrame() {
        Database.init();

        setTitle("ATM Simulator - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720, 480));
        setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("ATM Simulator");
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
        usernameField = new JTextField(20);
        PlaceholderUtil.setPlaceholder(usernameField, "Enter username");
        content.add(usernameField, c);

        c.gridx = 0;
        c.gridy = 2;
        content.add(new JLabel("Password:"), c);

        c.gridx = 1;
        passwordField = new JPasswordField(20);
        PlaceholderUtil.setPlaceholder(passwordField, "Password");
        content.add(passwordField, c);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(180, 40, 40));
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        content.add(statusLabel, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JButton login = new JButton("Login");
        JButton register = new JButton("Register");
        buttons.add(login);
        buttons.add(register);

        add(content, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        login.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            boolean usernameIsPlaceholder = Boolean.TRUE.equals(usernameField.getClientProperty("isPlaceholderActive"));
            boolean passwordIsPlaceholder = Boolean.TRUE.equals(passwordField.getClientProperty("isPlaceholderActive"));
            if (usernameIsPlaceholder || passwordIsPlaceholder || username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("Please enter your username and password.");
                return;
            }

            User u = AuthService.login(username, password);
            if (u != null) {
                statusLabel.setText(" ");
                new DashboardFrame(u);
                dispose();
            } else {
                statusLabel.setText("Login failed. Check your username/password.");
            }
        });

        register.addActionListener(e -> {
            new RegisterFrame();
            dispose();
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}