package pharmacy.gui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import pharmacy.service.AuthService;

public class SalesPanel extends JPanel {
    private final AuthService authService;

    public SalesPanel(AuthService authService) {
        this.authService = authService;
        setLayout(new BorderLayout());
        add(new JLabel("Sales Panel", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}