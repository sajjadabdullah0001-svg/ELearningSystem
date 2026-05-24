package com.smartlearn.ui;

import com.smartlearn.exception.AuthenticationException;
import com.smartlearn.model.User;
import com.smartlearn.service.AuthService;
import com.smartlearn.service.impl.AuthServiceImpl;
import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final AuthService authService = new AuthServiceImpl();

    public LoginFrame() {
        setTitle("SmartLearn Offline - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(700, 420));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("SmartLearn Offline", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(24f));

        JPanel form = new JPanel(new GridLayout(5, 1, 8, 8));
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> onLogin());
        form.add(loginButton);

        JLabel hint = new JLabel("Demo: admin@gmail.com | teacher@gmail.com | student@gmail.com (password: 123456)");

        root.add(title, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(hint, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void onLogin() {
        try {
            User user = authService.login(emailField.getText().trim(), new String(passwordField.getPassword()));
            DashboardFrame dashboard = new DashboardFrame(user);
            dashboard.setVisible(true);
            dispose();
        } catch (AuthenticationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
