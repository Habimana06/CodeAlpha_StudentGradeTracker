package com.codealpha.grade.ui;

import com.codealpha.grade.dao.UserDao;
import com.codealpha.grade.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Optional;

public class LoginFrame extends JFrame {
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final UserDao userDao = new UserDao();

    public LoginFrame() {
        super("Login - Student Grade Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel("Email:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START;
        form.add(emailField, c);
        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel("Password:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START;
        form.add(passwordField, c);

        JPanel buttons = new JPanel();
        JButton loginBtn = new JButton("Login");
        JButton signupBtn = new JButton("Sign Up");
        buttons.add(loginBtn);
        buttons.add(signupBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> onLogin());
        signupBtn.addActionListener(e -> onSignup());

        pack();
        setLocationRelativeTo(null);
    }

    private void onLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password.");
            return;
        }
        try {
            Optional<User> user = userDao.authenticate(email, password);
            if (user.isPresent()) {
                SwingUtilities.invokeLater(() -> {
                    dispose();
                    new MainFrame(user.get()).setVisible(true);
                });
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void onSignup() {
        new SignUpFrame(this).setVisible(true);
    }
}


