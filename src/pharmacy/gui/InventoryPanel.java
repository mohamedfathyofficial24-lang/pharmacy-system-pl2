package pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import pharmacy.model.Medicine;
import pharmacy.model.Restock;
import pharmacy.model.Supplier;
import pharmacy.model.User;
import pharmacy.service.AuthService;
import pharmacy.service.InventoryService;
import pharmacy.service.MedicineService;
import pharmacy.service.SupplierService;
import pharmacy.storage.DataFileException;

/**
 * The employee's screen: restock form + expiry / low-stock / restock-history tables.
 * The panel only reads the form and calls InventoryService; all rules live in the service.
 */
public class InventoryPanel extends JPanel {
    private static final Color RED = new Color(255, 150, 150);
    private static final Color ORANGE = new Color(255, 190, 120);
    private static final Color YELLOW = new Color(255, 245, 150);

    private final AuthService authService;
    private final InventoryService inventoryService;
    private final MedicineService medicineService;
    private final SupplierService supplierService;

    // other panels (Medicines, Sales) that must reload after a restock
    private final List<Runnable> refreshListeners = new ArrayList<>();

    // ---- restock form ----
    private final JComboBox<MedicineItem> medicineBox = new JComboBox<>();
    private final JComboBox<SupplierItem> supplierBox = new JComboBox<>();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));
    private final JButton restockButton = new JButton("Restock");
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel noSupplierLabel = new JLabel(" ");
    private boolean fillingBoxes = false;   // true while the combo boxes are being refilled by code

    // ---- tables ----
    private final DefaultTableModel expiredModel = model("Code", "Name", "Quantity", "Expiry");
    private final DefaultTableModel nearExpiryModel = model("Code", "Name", "Quantity", "Expiry", "Days left");
    private final DefaultTableModel lowStockModel = model("Code", "Name", "Quantity", "Expiry");
    private final DefaultTableModel historyModel = model("Date", "Medicine", "Supplier", "Quantity");

    public InventoryPanel(AuthService authService, InventoryService inventoryService,
                          MedicineService medicineService, SupplierService supplierService) {
        this.authService = authService;
        this.inventoryService = inventoryService;
        this.medicineService = medicineService;
        this.supplierService = supplierService;

        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);

        medicineBox.addActionListener(e -> {
            if (!fillingBoxes) {
                fillSupplierBox();
            }
        });
        restockButton.addActionListener(e -> handleRestock());
        refreshButton.addActionListener(e -> refresh());

        fillMedicineBox();
        renderTables();
        applyPermissions();
    }

    /** other panels register here to be reloaded after every successful restock (e.g. medicinePanel::refresh). */
    public void addRefreshListener(Runnable listener) {
        if (listener != null) {
            refreshListeners.add(listener);
        }
    }

    // ------------------------------------------------------------ layout

    private JPanel buildFormPanel() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.add(new JLabel("Medicine:"));
        row.add(medicineBox);
        row.add(new JLabel("Supplier:"));
        row.add(supplierBox);
        row.add(new JLabel("Quantity:"));
        row.add(quantitySpinner);
        row.add(restockButton);
        row.add(refreshButton);

        noSupplierLabel.setForeground(Color.RED);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Restock"));
        panel.add(row, BorderLayout.CENTER);
        panel.add(noSupplierLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Expired", new JScrollPane(table(expiredModel, RED)));
        tabs.addTab("Near expiry", new JScrollPane(table(nearExpiryModel, ORANGE)));
        tabs.addTab("Low stock", new JScrollPane(table(lowStockModel, YELLOW)));
        tabs.addTab("Restock history", new JScrollPane(table(historyModel, null)));
        return tabs;
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** a read-only table whose rows are painted with one color (or white if color is null). */
    private static JTable table(DefaultTableModel model, Color color) {
        JTable table = new JTable(model);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    c.setBackground(color == null ? Color.WHITE : color);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
        return table;
    }

    // ------------------------------------------------------------ events

    private void handleRestock() {
        MedicineItem medicine = (MedicineItem) medicineBox.getSelectedItem();
        SupplierItem supplier = (SupplierItem) supplierBox.getSelectedItem();
        if (medicine == null || supplier == null) {
            Dialogs.error(this, "Choose a medicine and a supplier first.");
            return;
        }
        int qty = (Integer) quantitySpinner.getValue();
        try {
            inventoryService.restock(medicine.code, supplier.id, qty);
        } catch (IllegalArgumentException | DataFileException ex) {
            Dialogs.error(this, ex.getMessage());
            return;
        } catch (RuntimeException ex) {
            // SecurityException, or the "stock has been reverted" error from the service
            Dialogs.error(this, ex instanceof SecurityException ? "You are not allowed to do this." : ex.getMessage());
            return;
        }
        quantitySpinner.setValue(1);
        refresh();
        for (Runnable listener : refreshListeners) {
            listener.run();
        }
        Dialogs.info(this, "Restocked " + qty + " x " + medicine.name + " from " + supplier.name + ".");
    }

    /** reloads the dropdowns and all four tables. */
    public final void refresh() {
        fillMedicineBox();
        renderTables();
    }

    // ------------------------------------------------------------ helpers

    private void fillMedicineBox() {
        MedicineItem previous = (MedicineItem) medicineBox.getSelectedItem();
        fillingBoxes = true;
        medicineBox.removeAllItems();
        MedicineItem toSelect = null;
        for (Medicine m : medicineService.list()) {
            MedicineItem item = new MedicineItem(m.getCode(), m.getName());
            medicineBox.addItem(item);
            if (previous != null && previous.code.equalsIgnoreCase(m.getCode())) {
                toSelect = item;
            }
        }
        if (toSelect != null) {
            medicineBox.setSelectedItem(toSelect);
        }
        fillingBoxes = false;
        fillSupplierBox();
    }

    /** the supplier list always matches the chosen medicine; with no supplier the Restock button is off. */
    private void fillSupplierBox() {
        supplierBox.removeAllItems();
        MedicineItem medicine = (MedicineItem) medicineBox.getSelectedItem();
        if (medicine != null) {
            for (Supplier s : supplierService.getSuppliersFor(medicine.code)) {
                supplierBox.addItem(new SupplierItem(s.getId(), s.getName(), s.getCompany()));
            }
        }
        boolean hasSupplier = supplierBox.getItemCount() > 0;
        noSupplierLabel.setText(medicine != null && !hasSupplier
                ? "No supplier is assigned to this medicine. Ask an admin to assign one." : " ");
        applyPermissions();
    }

    private void renderTables() {
        LocalDate today = LocalDate.now();

        expiredModel.setRowCount(0);
        for (Medicine m : inventoryService.getExpired()) {
            expiredModel.addRow(new Object[]{m.getCode(), m.getName(), m.getQuantity(), m.getExpiryDate()});
        }

        nearExpiryModel.setRowCount(0);
        for (Medicine m : inventoryService.getNearExpiry()) {
            long daysLeft = ChronoUnit.DAYS.between(today, m.getExpiryDate());
            nearExpiryModel.addRow(new Object[]{m.getCode(), m.getName(), m.getQuantity(), m.getExpiryDate(), daysLeft});
        }

        lowStockModel.setRowCount(0);
        for (Medicine m : inventoryService.getLowStock()) {
            lowStockModel.addRow(new Object[]{m.getCode(), m.getName(), m.getQuantity(), m.getExpiryDate()});
        }

        historyModel.setRowCount(0);
        for (Restock r : inventoryService.getRestockHistory()) {
            Medicine m = medicineService.findByCode(r.getMedicineCode());
            Supplier s = supplierService.findById(r.getSupplierId());
            historyModel.addRow(new Object[]{
                    r.getDate(),
                    m == null ? r.getMedicineCode() : m.getName(),
                    s == null ? "(deleted supplier #" + r.getSupplierId() + ")" : s.getName(),
                    r.getQuantity()});
        }
    }

    /** Restock is on only if the user may restock AND the chosen medicine has a supplier. */
    private void applyPermissions() {
        boolean allowed = authService.hasPermission(User.MANAGE_INVENTORY);
        restockButton.setEnabled(allowed && supplierBox.getItemCount() > 0);
        quantitySpinner.setEnabled(allowed);
    }

    // ---- small wrappers so the dropdowns show "code - name" and keep the real values ----

    private static final class MedicineItem {
        final String code;
        final String name;
        MedicineItem(String code, String name) { this.code = code; this.name = name; }
        @Override public String toString() { return code + " - " + name; }
    }

    private static final class SupplierItem {
        final int id;
        final String name;
        final String company;
        SupplierItem(int id, String name, String company) { this.id = id; this.name = name; this.company = company; }
        @Override public String toString() { return name + " (" + company + ")"; }
    }
}
