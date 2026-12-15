package pharmacy.gui;

import java.awt.*;
import javax.swing.*;

import pharmacy.service.AuthService;
import pharmacy.service.InventoryService;
import pharmacy.service.ReportService;
import pharmacy.service.SalesService;
import pharmacy.storage.FileManager;
import pharmacy.service.MedicineService;

public class ReportsPanel extends JPanel {
    private final AuthService authService;
    private final JTabbedPane jTabbedPane = new JTabbedPane();

    public ReportsPanel(AuthService authService) {
        this(authService, new ReportService(authService, new SalesService(new FileManager()), new MedicineService(), new InventoryService()));
    }

    public ReportsPanel(AuthService authService, ReportService reportService) {
        this.authService = authService;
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