package pharmacy.gui;

import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import pharmacy.service.MedicineService;
import pharmacy.model.Medicine;

public class InventoryReportPanel extends JPanel {
    // CONSTANTS
    private static final int LOW_STOCK_LIMIT = 30;
    private static final int NEAR_EXPIRY_DAYS = 60;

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

            if (status.contains("Expired")) c.setBackground(new Color(255, 150, 150)); // red
            else if (status.contains("Near Expiry")) c.setBackground(new Color(255, 230, 120)); // yellow
            else if (status.contains("Low Stock")) c.setBackground(new Color(255, 190, 120)); // orange
            else c.setBackground(Color.WHITE);
            c.setForeground(Color.BLACK);
            return c;
        }
    };


    // --- METHODS ---

    void renderInventoryTable(MedicineService medicineService){
        inventoryModel.setRowCount(0);
        int total = 0, low = 0, expired = 0, nearExpiry = 0;

        for (Medicine medicine : medicineService.list()){
            int medicineQuantity = medicine.getQuantity();
            long daysBeforeExpiration = ChronoUnit.DAYS.between(LocalDate.now(), medicine.getExpiryDate());

            boolean isLow = medicineQuantity < LOW_STOCK_LIMIT;
            boolean isExpired = daysBeforeExpiration <= 0;
            boolean isNear = !isExpired && daysBeforeExpiration < NEAR_EXPIRY_DAYS;

            String medicineInventoryStatus = isLow ? "Low Stock" : "OK";
            if (isExpired) medicineInventoryStatus += " + Expired";
            else if (isNear) medicineInventoryStatus += " + Near Expiry";
            else medicineInventoryStatus += " + Good";

            total++;
            if (isLow) low++;
            if (isExpired) expired++;
            if (isNear) nearExpiry++;

            // filter
            if (lowStockFilterRadioButton.isSelected() && !isLow) continue;
            if (expiredFilterRadioButton.isSelected() && !isExpired) continue;
            if (nearExpiryFilterRadioButton.isSelected() && !isNear) continue;

            inventoryModel.addRow(new Object[]{
                    medicine.getCode(),
                    medicine.getName(),
                    medicine.getQuantity(),
                    medicine.getExpiryDate(),
                    medicineInventoryStatus
            });
        }
        totalTextField.setText(String.valueOf(total));
        lowTextField.setText(String.valueOf(low));
        expiredTextField.setText(String.valueOf(expired));
        nearExpiredTextField.setText(String.valueOf(nearExpiry));
    }


    public InventoryReportPanel(MedicineService medicineService) {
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



        java.awt.event.ActionListener refresh = e -> renderInventoryTable(medicineService);
        allFilterRadioButton.addActionListener(refresh);
        lowStockFilterRadioButton.addActionListener(refresh);
        expiredFilterRadioButton.addActionListener(refresh);
        nearExpiryFilterRadioButton.addActionListener(refresh);

        renderInventoryTable(medicineService);









    }
}