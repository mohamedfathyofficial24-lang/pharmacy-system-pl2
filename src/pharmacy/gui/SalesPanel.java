package pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import pharmacy.model.Invoice;
import pharmacy.model.InvoiceItem;
import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.service.AuthService;
import pharmacy.service.MedicineService;
import pharmacy.service.SalesService;
import pharmacy.storage.DataFileException;

/**
 * The pharmacist's checkout screen.
 * Top: medicines that can be sold + quantity + Add to Cart.
 * Middle: the cart. Bottom: running total, Complete Sale, Clear Cart.
 * The panel has no business rules: it reads the form, calls SalesService and shows the result.
 */
public class SalesPanel extends JPanel {
    private final AuthService authService;
    private final SalesService salesService;
    private final MedicineService medicineService;

    private Invoice invoice;   // the cart of the sale in progress

    // ---- top: sellable medicines ----
    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel medicineModel = new DefaultTableModel(
            new String[]{"Code", "Name", "Category", "Price", "In stock"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable medicineTable = new JTable(medicineModel);
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
    private final JButton addToCartButton = new JButton("Add to Cart");

    // ---- middle: cart ----
    private final DefaultTableModel cartModel = new DefaultTableModel(
            new String[]{"Code", "Name", "Quantity", "Price", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JButton removeButton = new JButton("Remove");

    // ---- bottom ----
    private final JLabel totalLabel = new JLabel("Total: 0.00 EGP");
    private final JButton completeButton = new JButton("Complete Sale");
    private final JButton clearCartButton = new JButton("Clear Cart");

    public SalesPanel(AuthService authService, SalesService salesService, MedicineService medicineService) {
        this.authService = authService;
        this.salesService = salesService;
        this.medicineService = medicineService;

        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel center = new JPanel(new java.awt.GridLayout(2, 1, 0, 8));
        center.add(buildMedicinePanel());
        center.add(buildCartPanel());
        add(center, BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        connectEvents();
        applyPermissions();
        startNewInvoice();
        refresh();
    }

    // ------------------------------------------------------------ layout

    private JPanel buildMedicinePanel() {
        medicineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        medicineTable.getTableHeader().setReorderingAllowed(false);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.add(new JLabel("Search (name or code):"));
        searchRow.add(searchField);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        addRow.add(new JLabel("Quantity:"));
        addRow.add(quantitySpinner);
        addRow.add(addToCartButton);

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Medicines available for sale"));
        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(medicineTable), BorderLayout.CENTER);
        panel.add(addRow, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCartPanel() {
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getTableHeader().setReorderingAllowed(false);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(removeButton);

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Cart"));
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBottomPanel() {
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 24f));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(clearCartButton);
        buttons.add(completeButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(totalLabel, BorderLayout.WEST);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    // ------------------------------------------------------------ events

    private void connectEvents() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderMedicineTable(); }
            @Override public void removeUpdate(DocumentEvent e) { renderMedicineTable(); }
            @Override public void changedUpdate(DocumentEvent e) { renderMedicineTable(); }
        });

        // the spinner can never go above the stock of the selected medicine
        medicineTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSpinnerLimit();
            }
        });

        addToCartButton.addActionListener(e -> handleAddToCart());
        removeButton.addActionListener(e -> handleRemove());
        completeButton.addActionListener(e -> handleCompleteSale());
        clearCartButton.addActionListener(e -> handleClearCart());
    }

    private void handleAddToCart() {
        int row = medicineTable.getSelectedRow();
        if (row == -1) {
            Dialogs.error(this, "Select a medicine from the table first.");
            return;
        }
        String code = (String) medicineModel.getValueAt(row, 0);
        int qty = (Integer) quantitySpinner.getValue();
        try {
            salesService.addItem(invoice, code, qty);
            renderCart();
            quantitySpinner.setValue(1);
        } catch (IllegalArgumentException | DataFileException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SecurityException ex) {
            Dialogs.notAllowed(this);
        }
    }

    private void handleRemove() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            Dialogs.error(this, "Select a line in the cart first.");
            return;
        }
        String code = (String) cartModel.getValueAt(row, 0);
        try {
            salesService.removeItem(invoice, code);
            renderCart();
        } catch (IllegalArgumentException | DataFileException ex) {
            Dialogs.error(this, ex.getMessage());
        } catch (SecurityException ex) {
            Dialogs.notAllowed(this);
        }
    }

    private void handleCompleteSale() {
        try {
            salesService.completeSale(invoice);
            Invoice finished = invoice;
            // SalesService changed the stock in the file, so reload the shared medicine list
            medicineService.reload();
            startNewInvoice();
            refresh();
            ReceiptDialog.show(this, finished);
        } catch (IllegalArgumentException | DataFileException ex) {
            // the stock may have changed since the item was added: show what is really there now
            medicineService.reload();
            renderMedicineTable();
            Dialogs.error(this, ex.getMessage());
        } catch (SecurityException ex) {
            Dialogs.notAllowed(this);
        }
    }

    private void handleClearCart() {
        if (invoice.getItems().isEmpty()) {
            return;
        }
        if (Dialogs.confirm(this, "Remove everything from the cart?")) {
            startNewInvoice();
        }
    }

    // ------------------------------------------------------------ helpers

    /** starts an empty cart (next invoice number, current time, logged-in pharmacist). */
    private void startNewInvoice() {
        try {
            invoice = salesService.startSale(authService.getCurrentUser());
        } catch (SecurityException | IllegalArgumentException | DataFileException ex) {
            invoice = new Invoice(0, authService.getCurrentUser() == null ? "" : authService.getCurrentUser().getUsername());
            Dialogs.error(this, ex instanceof SecurityException ? "You are not allowed to do this." : ex.getMessage());
        }
        renderCart();
    }

    /** reloads the medicine table (call this after the stock changed somewhere else). */
    public final void refresh() {
        renderMedicineTable();
        renderCart();
    }

    private void renderMedicineTable() {
        medicineModel.setRowCount(0);
        List<Medicine> found = medicineService.search(searchField.getText());
        found.sort((x, y) -> x.getName().compareToIgnoreCase(y.getName()));
        for (Medicine m : found) {
            if (m.isExpired() || m.getQuantity() <= 0) {
                continue;   // only medicines that can really be sold
            }
            medicineModel.addRow(new Object[]{m.getCode(), m.getName(), m.getCategory(), m.getPrice(), m.getQuantity()});
        }
        updateSpinnerLimit();
    }

    private void updateSpinnerLimit() {
        int row = medicineTable.getSelectedRow();
        int stock = row == -1 ? 1 : Math.max(1, (Integer) medicineModel.getValueAt(row, 4));
        quantitySpinner.setModel(new SpinnerNumberModel(1, 1, stock, 1));
    }

    private void renderCart() {
        cartModel.setRowCount(0);
        for (InvoiceItem item : invoice.getItems()) {
            cartModel.addRow(new Object[]{
                    item.getMedicineCode(),
                    item.getMedicineName(),
                    item.getQuantity(),
                    String.format("%.2f", item.getUnitPrice()),
                    String.format("%.2f", item.getSubtotal())});
        }
        totalLabel.setText(String.format("Total: %.2f EGP", invoice.getTotal()));
    }

    /** the tab is only shown with MAKE_SALE, but the buttons are switched off too (the service enforces it anyway). */
    private void applyPermissions() {
        boolean allowed = authService.hasPermission(User.MAKE_SALE);
        addToCartButton.setEnabled(allowed);
        removeButton.setEnabled(allowed);
        completeButton.setEnabled(allowed);
        clearCartButton.setEnabled(allowed);
    }
}
