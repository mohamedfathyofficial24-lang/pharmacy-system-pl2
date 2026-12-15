package pharmacy.gui;

// MERGE NOTE: kept our version (header + logout + tabs).
//  - Turned on the TODO(auth) lines because AuthService is ready now (came from main):
//    getCurrentUser(), hasPermission(...) and logout().
//  - Each tab only shows if the logged-in user has the permission for it.

import javax.swing.*;

import pharmacy.model.User;
import pharmacy.service.AuthService;
import pharmacy.service.InventoryService;
import pharmacy.service.MedicineService;
import pharmacy.service.ReportService;
import pharmacy.service.SalesService;
import pharmacy.service.SupplierService;
import pharmacy.storage.FileManager;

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
        // One set of services shared by every panel, so they all see the same in-memory lists.
        MedicineService medicineService = new MedicineService(authService);
        SupplierService supplierService = new SupplierService(authService, medicineService);
        SalesService salesService = new SalesService(authService, new FileManager());
        InventoryService inventoryService = new InventoryService(authService, medicineService, supplierService);
        ReportService reportService = new ReportService(authService, salesService, medicineService, inventoryService);

        MedicinePanel medicinePanel = null;
        SalesPanel salesPanel = null;
        ReportsPanel reportsPanel = null;
        SupplierPanel supplierPanel = null;

        JTabbedPane tabbedPane = new JTabbedPane();
        if (authService.hasPermission(User.MANAGE_USERS)) {
            tabbedPane.addTab("Users", new UserPanel(authService));
        }
        if (authService.hasPermission(User.MANAGE_MEDICINES)) {
            medicinePanel = new MedicinePanel(authService, medicineService);
            tabbedPane.addTab("Medicines", medicinePanel);
        }
        if (authService.hasPermission(User.MANAGE_SUPPLIERS)) {
            supplierPanel = new SupplierPanel(authService, supplierService, medicineService);
            tabbedPane.addTab("Suppliers", supplierPanel);
        }
        if (authService.hasPermission(User.MAKE_SALE)) {
            salesPanel = new SalesPanel(authService, salesService, medicineService);
            tabbedPane.addTab("Sales", salesPanel);
        }
        if (authService.hasPermission(User.MANAGE_INVENTORY)) {
            InventoryPanel inventoryPanel = new InventoryPanel(authService, inventoryService, medicineService, supplierService);
            // after a restock the Medicines and Sales tabs (if this user has them) must reload
            if (medicinePanel != null) {
                inventoryPanel.addRefreshListener(medicinePanel::refresh);
            }
            if (salesPanel != null) {
                inventoryPanel.addRefreshListener(salesPanel::refresh);
            }
            tabbedPane.addTab("Inventory", inventoryPanel);
        }
        if (authService.hasPermission(User.VIEW_REPORTS)) {
            reportsPanel = new ReportsPanel(authService, reportService);
            tabbedPane.addTab("Reports", reportsPanel);
        }

        final ReportsPanel reportsTab = reportsPanel;
        final SupplierPanel suppliersTab = supplierPanel;
        tabbedPane.addChangeListener(e -> {
            java.awt.Component selected = tabbedPane.getSelectedComponent();
            if (reportsTab != null && selected == reportsTab) {
                reportsTab.refresh();
            }
            if (suppliersTab != null && selected == suppliersTab) {
                suppliersTab.refresh();
            }
        });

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
