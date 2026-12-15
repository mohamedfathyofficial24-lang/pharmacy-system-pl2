package pharmacy.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import pharmacy.model.InventoryReport;
import pharmacy.service.ReportService;

public class InventoryReportPanel extends JPanel {
    private final ReportService reportService;

    // CONSTANTS

    // TOP PANELS
    JPanel topPanel = new JPanel(new GridLayout(2, 1, 8, 8));

    JPanel topUpperPanel = new JPanel(new GridLayout(2, 1, 8, 8));
    JPanel summaryGridPanel = new JPanel(new GridLayout(1, 4, 8, 8));

    JPanel topLowerPanel = new JPanel(new GridLayout(2, 1, 8, 8));
    JPanel filterGridPanel = new JPanel(new GridLayout(1, 4, 8, 8));


    // TOP UPPER PANEL
    JLabel summaryLabel = new JLabel("Summary: ");

    JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel totalLabel = new JLabel("Total");
    JTextField totalTextField = new JTextField(10);

    JPanel lowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel lowLabel = new JLabel("Low");
    JTextField lowTextField = new JTextField(10);

    JPanel expiredPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel expiredLabel = new JLabel("Expired");
    JTextField expiredTextField = new JTextField(10);

    JPanel nearExpiredPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel nearExpiredLabel = new JLabel("Near Expired");
    JTextField nearExpiredTextField = new JTextField(10);


    // TOP LOWER PANEL
    JLabel filterLabel = new JLabel("Filter: ");

    JPanel allFilterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel allFilterLabel = new JLabel("All");
    JRadioButton allFilterRadioButton = new JRadioButton();

    JPanel lowStockFilterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel lowStockFilterLabel = new JLabel("Low Stock Only");
    JRadioButton lowStockFilterRadioButton = new JRadioButton();

    JPanel expiredFilterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel expiredFilterLabel = new JLabel("Expired Only");
    JRadioButton expiredFilterRadioButton = new JRadioButton();

    JPanel nearExpiryFilterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel nearExpiryFilterLabel = new JLabel("Near Expired Only");
    JRadioButton nearExpiryFilterRadioButton = new JRadioButton();

    ButtonGroup filterGroup = new ButtonGroup();

    // CENTER

    DefaultTableModel inventoryModel = new DefaultTableModel(
            new Object[]{"Code", "Name", "Quantity", "Expiry", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    JTable inventoryTable = new JTable(inventoryModel) {
        @Override
        public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
            Component c = super.prepareRenderer(renderer, row, column);

            if (isRowSelected(row)) return c;

            int modelRow = convertRowIndexToModel(row);
            String status = String.valueOf(inventoryModel.getValueAt(modelRow, 4));

            if (status.equals(InventoryReport.STATUS_EXPIRED)) c.setBackground(new Color(255, 150, 150)); // red
            else if (status.equals(InventoryReport.STATUS_NEAR_EXPIRY)) c.setBackground(new Color(255, 230, 120)); // yellow
            else if (status.equals(InventoryReport.STATUS_LOW_STOCK)) c.setBackground(new Color(255, 190, 120)); // orange
            else c.setBackground(Color.WHITE);
            c.setForeground(Color.BLACK);
            return c;
        }
    };


    // --- METHODS ---

    void renderInventoryTable(ReportService reportService){
        inventoryModel.setRowCount(0);
        InventoryReport report;
        try {
            report = reportService.getInventoryReport();
        } catch (SecurityException ex) {
            Dialogs.notAllowed(this);
            return;
        }

        for (InventoryReport.Row row : report.getRows()){
            // filter
            if (lowStockFilterRadioButton.isSelected() && !row.getStatus().equals(InventoryReport.STATUS_LOW_STOCK)) continue;
            if (expiredFilterRadioButton.isSelected() && !row.getStatus().equals(InventoryReport.STATUS_EXPIRED)) continue;
            if (nearExpiryFilterRadioButton.isSelected() && !row.getStatus().equals(InventoryReport.STATUS_NEAR_EXPIRY)) continue;

            inventoryModel.addRow(new Object[]{
                    row.getCode(),
                    row.getName(),
                    row.getQuantity(),
                    row.getExpiryDate(),
                    row.getStatus()
            });
        }
        totalTextField.setText(String.valueOf(report.getTotalCount()));
        lowTextField.setText(String.valueOf(report.getLowStockCount()));
        expiredTextField.setText(String.valueOf(report.getExpiredCount()));
        nearExpiredTextField.setText(String.valueOf(report.getNearExpiryCount()));
    }


    public void refresh() {
        renderInventoryTable(reportService);
    }

    public InventoryReportPanel(ReportService reportService) {
        this.reportService = reportService;
        this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        this.add(topPanel, BorderLayout.NORTH);
        this.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        // TOP UPPER PANEL
        topPanel.add(topUpperPanel, BorderLayout.NORTH);
        topPanel.add(topLowerPanel, BorderLayout.SOUTH);

        topUpperPanel.add(summaryLabel, BorderLayout.NORTH);
        topUpperPanel.add(summaryGridPanel, BorderLayout.SOUTH);

        totalPanel.add(totalLabel);
        totalPanel.add(totalTextField);

        lowPanel.add(lowLabel);
        lowPanel.add(lowTextField);

        expiredPanel.add(expiredLabel);
        expiredPanel.add(expiredTextField);

        nearExpiredPanel.add(nearExpiredLabel);
        nearExpiredPanel.add(nearExpiredTextField);

        summaryGridPanel.add(totalPanel);
        summaryGridPanel.add(lowPanel);
        summaryGridPanel.add(expiredPanel);
        summaryGridPanel.add(nearExpiredPanel);

        totalTextField.setEditable(false);
        lowTextField.setEditable(false);
        expiredTextField.setEditable(false);
        nearExpiredTextField.setEditable(false);

        // TOP LOWER PANEL
        topLowerPanel.add(filterLabel, BorderLayout.NORTH);
        topLowerPanel.add(filterGridPanel, BorderLayout.SOUTH);

        allFilterPanel.add(allFilterLabel);
        allFilterPanel.add(allFilterRadioButton);

        lowStockFilterPanel.add(lowStockFilterLabel);
        lowStockFilterPanel.add(lowStockFilterRadioButton);

        expiredFilterPanel.add(expiredFilterLabel);
        expiredFilterPanel.add(expiredFilterRadioButton);

        nearExpiryFilterPanel.add(nearExpiryFilterLabel);
        nearExpiryFilterPanel.add(nearExpiryFilterRadioButton);

        filterGridPanel.add(allFilterPanel);
        filterGridPanel.add(lowStockFilterPanel);
        filterGridPanel.add(expiredFilterPanel);
        filterGridPanel.add(nearExpiryFilterPanel);

        filterGroup.add(allFilterRadioButton);
        filterGroup.add(lowStockFilterRadioButton);
        filterGroup.add(expiredFilterRadioButton);
        filterGroup.add(nearExpiryFilterRadioButton);

        allFilterRadioButton.setSelected(true);

        // CENTER



        java.awt.event.ActionListener refresh = e -> this.refresh();
        allFilterRadioButton.addActionListener(refresh);
        lowStockFilterRadioButton.addActionListener(refresh);
        expiredFilterRadioButton.addActionListener(refresh);
        nearExpiryFilterRadioButton.addActionListener(refresh);

        this.refresh();









    }
}