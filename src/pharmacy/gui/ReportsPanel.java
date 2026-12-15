package pharmacy.gui;

import java.awt.*;
import java.io.File;
import javax.swing.*;

import pharmacy.model.Medicine;
import pharmacy.service.*;
import pharmacy.storage.FileManager;

public class ReportsPanel extends JPanel {
    private AuthService authService;
    private final ReportService reportService;
    private final JTabbedPane jTabbedPane = new JTabbedPane();

    public ReportsPanel(AuthService authService) {
        this.authService = authService;
        FileManager fileManager = new FileManager();
        SalesService salesService = new SalesService(fileManager);
        MedicineService medicineService = new MedicineService();
        SupplierService supplierService = new SupplierService(authService);
        InventoryService inventoryService = new InventoryService(authService, medicineService, supplierService);
        ReportService reportService = new ReportService(authService, salesService, medicineService, inventoryService);
        this(authService, reportService);
    }

    public ReportsPanel(AuthService authService, ReportService reportService) {
        this.authService = authService;
        this.reportService = reportService;
        setLayout(new BorderLayout());
        add(jTabbedPane, BorderLayout.CENTER);

        jTabbedPane.addTab("Sales", new SalesReportPanel(reportService));
        jTabbedPane.addTab("Inventory", new InventoryReportPanel(reportService));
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