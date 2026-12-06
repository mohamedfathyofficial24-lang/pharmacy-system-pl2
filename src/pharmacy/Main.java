package pharmacy;

// MERGE NOTE: kept our version. The main version had "//TO DO" and an extra "});" (did not compile).

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import pharmacy.gui.LoginFrame;
import pharmacy.service.AuthService;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        AuthService authService = new AuthService();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrame loginFrame = new LoginFrame(authService);
                loginFrame.setVisible(true);
            }
        });
    }
}
