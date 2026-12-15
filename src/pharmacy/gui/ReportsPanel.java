package pharmacy.gui;

import java.awt.*;
import javax.swing.*;

import pharmacy.service.AuthService;
import pharmacy.service.InventoryService;
import pharmacy.service.ReportService;
import pharmacy.service.SalesService;
import pharmacy.service.SupplierService;
import pharmacy.storage.FileManager;
import pharmacy.service.MedicineService;

public class ReportsPanel extends JPanel {
    private final AuthService authService;
    private final JTabbedPane jTabbedPane = new JTabbedPane();
    private final SalesReportPanel salesReportPanel;
    private final InventoryReportPanel inventoryReportPanel;

    public ReportsPanel(AuthService authService) {
        this(authService, buildReportService(authService));
    }

    // wires the services the report needs (used when the panel is created without a ReportService)
    private static ReportService buildReportService(AuthService authService) {
        MedicineService medicineService = new MedicineService(authService);
        SupplierService supplierService = new SupplierService(authService, medicineService);
        return new ReportService(authService, new SalesService(authService, new FileManager()),
                medicineService, new InventoryService(authService, medicineService, supplierService));
    }

    public ReportsPanel(AuthService authService, ReportService reportService) {
        this.authService = authService;
        setLayout(new BorderLayout());
        add(jTabbedPane, BorderLayout.CENTER);

        salesReportPanel = new SalesReportPanel(reportService);
        inventoryReportPanel = new InventoryReportPanel(reportService);
        jTabbedPane.addTab("Sales", salesReportPanel);
        jTabbedPane.addTab("Inventory", inventoryReportPanel);

        jTabbedPane.addChangeListener(e -> {
            Component selected = jTabbedPane.getSelectedComponent();
            if (selected == inventoryReportPanel) {
                inventoryReportPanel.refresh();
            } else if (selected == salesReportPanel) {
                salesReportPanel.refresh();
            }
        });
    }

    public void refresh() {
        salesReportPanel.refresh();
        inventoryReportPanel.refresh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame jFrame = new JFrame("ReportsPanel");
            jFrame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            jFrame.setResizable(false);
            jFrame.setSize(1000, 600);
            jFrame.setLocationRelativeTo(null);
            jFrame.add(new ReportsPanel(new AuthService()));
            jFrame.setVisible(true);
        });
    }
}