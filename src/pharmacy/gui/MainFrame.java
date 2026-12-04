package pharmacy.gui;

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

        // TODO(auth): User currentUser = authService.getCurrentUser();
        User currentUser = null;
        String name = currentUser != null ? currentUser.getName() : "";
        String role = currentUser != null ? currentUser.getRole() : "";

        JLabel userLabel = new JLabel("Logged in as: " + name + " (" + role + ")");
        JButton logoutButton = new JButton("Logout");

        headerPanel.add(userLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        // TODO(auth): if (authService.hasPermission(User.MANAGE_USERS)) {
        if (true) {
            tabbedPane.addTab("Users", new UserPanel(authService));
        }
        // TODO(auth): if (authService.hasPermission(User.MANAGE_MEDICINES)) {
        if (true) {
            tabbedPane.addTab("Medicines", new MedicinePanel(authService));
        }
        // TODO(auth): if (authService.hasPermission(User.MANAGE_SUPPLIERS)) {
        if (true) {
            tabbedPane.addTab("Suppliers", new SupplierPanel(authService));
        }
        // TODO(auth): if (authService.hasPermission(User.MAKE_SALE)) {
        if (true) {
            tabbedPane.addTab("Sales", new SalesPanel(authService));
        }
        // TODO(auth): if (authService.hasPermission(User.MANAGE_INVENTORY)) {
        if (true) {
            tabbedPane.addTab("Inventory", new InventoryPanel(authService));
        }
        // TODO(auth): if (authService.hasPermission(User.VIEW_REPORTS)) {
        if (true) {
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
        // TODO(auth): authService.logout();
        LoginFrame loginFrame = new LoginFrame(authService);
        loginFrame.setVisible(true);
        dispose();
    }
}
