package pharmacy.gui;

// MERGE NOTE: kept our version (screen written by code, no GUI designer).
//  - Turned on the real login: now we call authService.login(...) instead of "if (true)".
//  - Deleted LoginFrame.form (it belonged to the GUI-designer version from main).

import javax.swing.*;

import pharmacy.model.User;
import pharmacy.service.AuthService;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JLabel errorLabel;

    public LoginFrame(AuthService authService) {
        this.authService = authService;

        setTitle("Login");
        setSize(400, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        errorLabel = new JLabel("", SwingConstants.LEFT);
        errorLabel.setForeground(Color.RED);
        formPanel.add(errorLabel);

        loginButton = new JButton("Login");
        formPanel.add(loginButton);

        add(formPanel, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Ask AuthService to check the username and password
        User loggedInUser = authService.login(username, password);

        passwordField.setText("");

        if (loggedInUser != null) {
            errorLabel.setText("");
            MainFrame mainFrame = new MainFrame(authService);
            mainFrame.setVisible(true);
            dispose();
        } else {
            errorLabel.setText("Invalid username or password.");
        }
    }
}
