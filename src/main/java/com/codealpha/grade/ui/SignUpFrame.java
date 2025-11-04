package com.codealpha.grade.ui;

import com.codealpha.grade.dao.UserDao;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class SignUpFrame extends JDialog {
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private final UserDao userDao = new UserDao();

    public SignUpFrame(JFrame owner) {
        super(owner, "Sign Up", true);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.LINE_END;
        form.add(new JLabel("Name:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; form.add(nameField, c);
        c.gridx = 0; c.gridy = 1; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Email:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; form.add(emailField, c);
        c.gridx = 0; c.gridy = 2; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Password:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; form.add(passwordField, c);
        c.gridx = 0; c.gridy = 3; c.anchor = GridBagConstraints.LINE_END; form.add(new JLabel("Confirm:"), c);
        c.gridx = 1; c.anchor = GridBagConstraints.LINE_START; form.add(confirmField, c);

        JPanel buttons = new JPanel();
        JButton createBtn = new JButton("Create Account");
        JButton cancelBtn = new JButton("Cancel");
        buttons.add(createBtn); buttons.add(cancelBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        createBtn.addActionListener(e -> onCreate());
        cancelBtn.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    private void onCreate() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pw = new String(passwordField.getPassword());
        String pw2 = new String(confirmField.getPassword());
        if (name.isEmpty() || email.isEmpty() || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields required.");
            return;
        }
        if (!pw.equals(pw2)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }
        try {
            userDao.signUp(name, email, pw);
            JOptionPane.showMessageDialog(this, "Account created. You can login now.");
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Sign up failed: " + ex.getMessage());
        }
    }
}


