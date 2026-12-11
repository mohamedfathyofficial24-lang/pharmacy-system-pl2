package pharmacy.gui;

// MERGE NOTE: kept our version (header + logout + tabs).
//  - Turned on the TODO(auth) lines because AuthService is ready now (came from main):
//    getCurrentUser(), hasPermission(...) and logout().
//  - Each tab only shows if the logged-in user has the permission for it.

import javax.swing.*;

import pharmacy.model.User;
import pharmacy.service.AuthService;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {
    private final AuthService authService;

    public MainFrame(AuthService authService) {
        this.authService = authService;

        setTitle("Pharmacy Management System");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        User currentUser = authService.getCurrentUser();
        String name = currentUser != null ? currentUser.getName() : "";
        String role = currentUser != null ? currentUser.getRole() : "";

        JLabel userLabel = new JLabel("Logged in as: " + name + " (" + role + ")");
        JButton logoutButton = new JButton("Logout");

        headerPanel.add(userLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Tabs (each one depends on the user's permissions)
        JTabbedPane tabbedPane = new JTabbedPane();
        if (authService.hasPermission(User.MANAGE_USERS)) {
            tabbedPane.addTab("Users", new UserPanel(authService));
        }
        if (authService.hasPermission(User.MANAGE_MEDICINES)) {
            tabbedPane.addTab("Medicines", new MedicinePanel(authService));
        }
        if (authService.hasPermission(User.MANAGE_SUPPLIERS)) {
            tabbedPane.addTab("Suppliers", new SupplierPanel(authService));
        }
        if (authService.hasPermission(User.MAKE_SALE)) {
            tabbedPane.addTab("Sales", new SalesPanel(authService));
        }
        if (authService.hasPermission(User.MANAGE_INVENTORY)) {
            tabbedPane.addTab("Inventory", new InventoryPanel(authService));
        }
        if (authService.hasPermission(User.VIEW_REPORTS)) {
            tabbedPane.addTab("Reports", new ReportsPanel(authService));
        }

        add(tabbedPane, BorderLayout.CENTER);
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });
    }

    private void handleLogout() {
        authService.logout();
        LoginFrame loginFrame = new LoginFrame(authService);
        loginFrame.setVisible(true);
        dispose();
    }
}
