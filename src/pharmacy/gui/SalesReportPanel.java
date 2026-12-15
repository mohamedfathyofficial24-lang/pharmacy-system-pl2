package pharmacy.gui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import pharmacy.model.DailySalesReport;
import pharmacy.model.Invoice;
import pharmacy.model.InvoiceItem;
import pharmacy.service.ReportService;
import pharmacy.util.Validator;

public class SalesReportPanel extends JPanel {
    private final ReportService reportService;

    // --- Top ---
    JLabel dateLabel = new JLabel("DATE (yyyy-mm-dd): ");
    JTextField dateTextField = new JTextField(20);
    JLabel numberOfInvoicesLabel = new JLabel("Total Invoices: ");
    JTextField numberOfInvoicesTextField = new JTextField(4);

    // --- Left side ---
    DefaultTableModel invoiceTableModel = new DefaultTableModel(
            new Object[]{"Invoice (ID)", "Time", "Total (EGP)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable invoiceTable = new JTable(invoiceTableModel);

    // --- Right side ---
    JLabel selectedInvoiceLabel = new JLabel("[Select an Invoice]");
    DefaultTableModel receiptModel = new DefaultTableModel(
            new Object[]{"Medicine Name", "Bought Quantity", "Total (Price * Quantity)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable receiptTable = new JTable(receiptModel);
    JLabel totalLabel = new JLabel("Total: ");
    JTextField totalTextField = new JTextField(10);

    //========= METHODS ===============
    void renderInvoiceTableForSelectedDate(LocalDate date) {
        invoiceTableModel.setRowCount(0);
        DailySalesReport report;
        try {
            report = reportService.getDailySales(date);
        } catch (SecurityException ex) {
            Dialogs.notAllowed(this);
            return;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Invoice invoice : report.getInvoices()) {
            invoiceTableModel.addRow(new Object[]{
                    invoice.getId(),
                    invoice.getDateTime().format(fmt),
                    invoice.getTotal()
            });
        }
        numberOfInvoicesTextField.setText(String.valueOf(report.getTransactionCount()));
        renderReceiptTable();
    }

    Invoice getSelectedInvoice() {
        int row = invoiceTable.getSelectedRow();
        if (row == -1) return null;
        int id = (int) invoiceTableModel.getValueAt(row, 0);
        try {
            return reportService.getTransactionDetails(id);
        } catch (IllegalArgumentException | SecurityException ex) {
            return null;
        }
    }

    void renderReceiptTable() {
        Invoice invoice = getSelectedInvoice();
        receiptModel.setRowCount(0);
        if (invoice == null) {
            selectedInvoiceLabel.setText("[Select an Invoice]");
            totalTextField.setText("");
            return;
        }
        selectedInvoiceLabel.setText("Invoice #" + invoice.getId());
        for (InvoiceItem item : invoice.getItems()) {
            receiptModel.addRow(new Object[]{item.getMedicineName(), item.getQuantity(), item.getSubtotal()});
        }
        totalTextField.setText(String.format("%.2f", invoice.getTotal()));
    }

    // Listener setup methods: call each ONCE from the constructor.
    private void setupInvoiceSelection() {
        invoiceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        invoiceTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) renderReceiptTable();
        });
    }

    private void setupDateField() {
        dateTextField.setText(LocalDate.now().toString());
        dateTextField.addActionListener(e -> {
            try {
                renderInvoiceTableForSelectedDate(Validator.parseDate("Date", dateTextField.getText()));
            } catch (IllegalArgumentException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        });
    }

    // ======== CONSTRUCTOR ====================
    public void refresh() {
        try {
            LocalDate date = Validator.parseDate("Date", dateTextField.getText());
            renderInvoiceTableForSelectedDate(date);
        } catch (IllegalArgumentException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    public SalesReportPanel(ReportService reportService) {
        this.reportService = reportService;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(dateLabel);
        topPanel.add(dateTextField);
        topPanel.add(numberOfInvoicesLabel);
        topPanel.add(numberOfInvoicesTextField);

        JPanel leftRightContainerPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        JPanel leftPanel = new JPanel(new BorderLayout());
        JPanel rightPanel = new JPanel(new BorderLayout());
        leftRightContainerPanel.add(leftPanel);
        leftRightContainerPanel.add(rightPanel);

        leftPanel.add(new JScrollPane(invoiceTable), BorderLayout.CENTER);

        rightPanel.add(selectedInvoiceLabel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(receiptTable), BorderLayout.CENTER);
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.add(totalLabel);
        totalPanel.add(totalTextField);
        rightPanel.add(totalPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(leftRightContainerPanel, BorderLayout.CENTER);

        numberOfInvoicesTextField.setEditable(false);
        totalTextField.setEditable(false);

        setupInvoiceSelection();
        setupDateField();
        renderInvoiceTableForSelectedDate(LocalDate.now());   // last, after everything is wired
    }
}