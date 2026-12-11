package pharmacy;

import javax.swing.*;
import pharmacy.gui.LoginFrame;
import pharmacy.service.AuthService;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AuthService authService = new AuthService();
            new LoginFrame(authService).setVisible(true);
        });
    }
}
