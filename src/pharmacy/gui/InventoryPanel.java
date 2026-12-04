package pharmacy.gui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import pharmacy.service.AuthService;

public class InventoryPanel extends JPanel {
    private final AuthService authService;

    public InventoryPanel(AuthService authService) {
        this.authService = authService;
        setLayout(new BorderLayout());
        add(new JLabel("Inventory Panel", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}