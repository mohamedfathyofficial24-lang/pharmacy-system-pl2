package pharmacy.gui;

import javax.swing.*;

import pharmacy.model.User;
import pharmacy.service.AuthService;

public class LoginFrame extends JFrame{
    private JPanel panel1;
    private JButton loginButton;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel passwordText;
    private JLabel usernameText;
    private final AuthService authService;


    public LoginFrame(AuthService authService) {
        this.authService = authService;

        setTitle("Pharmacy Login");
        setContentPane(panel1);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            User currentUser = this.authService.login(username, password);
            if (currentUser != null) {
                JOptionPane.showMessageDialog(panel1, "Login successful");
                MainFrame mainFrame = new MainFrame(this.authService);
                mainFrame.setVisible(true);   // show the main window
                this.dispose();                    // close the login window
            } else {
                JOptionPane.showMessageDialog(panel1, "Invalid username or password");
            }
        });
    }

    public JPanel getPanel() {
        return panel1;
    }
}