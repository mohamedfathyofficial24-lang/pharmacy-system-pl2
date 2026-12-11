package pharmacy.gui;

// MERGE NOTE: combined both versions.
//  - The screen (search, table, buttons) comes from main.
//  - The constructor takes AuthService (from our branch) because MainFrame calls new MedicinePanel(authService).

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import pharmacy.model.Medicine;
import pharmacy.service.AuthService;
import pharmacy.service.MedicineService;

public class MedicinePanel extends JPanel {
    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = new JButton("Search");

    // Table components
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Category", "Price", "Quantity", "Expiry"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Make table cells non-editable
        }
    };
    private final JTable medicineTable = new JTable(tableModel);
    private TableRowSorter<DefaultTableModel> sorter;

    // Form fields
    private final JTextField codeField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField quantityField = new JTextField();
    private final JTextField expiryField = new JTextField();

    // Buttons
    private final JButton addButton = new JButton("Add");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final MedicineService medicineService = new MedicineService();

    public MedicinePanel(AuthService authService) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel();
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(searchButton);
        add(top, BorderLayout.NORTH);

        initCenterTable();
        initRightFormPanel();
        initBottomButtonPanel();
        initListeners();

        refresh();
    }

    private void initCenterTable() {
        medicineTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        medicineTable.setRowHeight(24);

        // Setting the sorting
        sorter = new TableRowSorter<>(tableModel);
        medicineTable.setRowSorter(sorter);

        // Custom cell renderer
        medicineTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    return c;
                }

                int modelRow = table.convertRowIndexToModel(row);
                int qty = Integer.parseInt(tableModel.getValueAt(modelRow, 4).toString());
                String expiryStr = tableModel.getValueAt(modelRow, 5).toString();
                
                if (expiryStr.isEmpty()) {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                    return c;
                }

                LocalDate expiry = LocalDate.parse(expiryStr, DATE_FMT);
                LocalDate today = LocalDate.now();

                if (expiry.isBefore(today)) {
                    // Expired (Red)
                    c.setBackground(new Color(255, 102, 102));
                    c.setForeground(Color.BLACK);
                } else if (!expiry.isAfter(today.plusDays(30))) {
                    // Almost Expired (Orange)
                    c.setBackground(new Color(255, 178, 102));
                    c.setForeground(Color.BLACK);
                } else if (qty <= 5) {
                    // Low Stock (Yellow)
                    c.setBackground(new Color(255, 255, 153));
                    c.setForeground(Color.BLACK);
                } else {
                    // Normal (White)
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
        add(new JScrollPane(medicineTable), BorderLayout.CENTER);
    }

    private void initRightFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Medicine Details"));
        formPanel.setPreferredSize(new Dimension(280, 230));

        formPanel.add(new JLabel("ID:"));
        formPanel.add(codeField);
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryField);
        formPanel.add(new JLabel("Price:"));
        formPanel.add(priceField);
        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);
        formPanel.add(new JLabel("Expiry (yyyy-MM-dd):"));
        formPanel.add(expiryField);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.add(formPanel, BorderLayout.NORTH);
        add(rightWrapper, BorderLayout.EAST);
    }

    private void initBottomButtonPanel() {
        JPanel bottom = new JPanel();
        bottom.add(addButton);
        bottom.add(editButton);
        bottom.add(deleteButton);
        bottom.add(clearButton);
        add(bottom, BorderLayout.SOUTH);
    }

    private void initListeners() {
        // Action listeners for buttons and search field
        searchButton.addActionListener(e -> filterTable());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        });

        medicineTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && medicineTable.getSelectedRow() != -1) {
                int modelRow = medicineTable.convertRowIndexToModel(medicineTable.getSelectedRow());
                codeField.setText(tableModel.getValueAt(modelRow, 0).toString());
                nameField.setText(tableModel.getValueAt(modelRow, 1).toString());
                categoryField.setText(tableModel.getValueAt(modelRow, 2).toString());
                priceField.setText(tableModel.getValueAt(modelRow, 3).toString());
                quantityField.setText(tableModel.getValueAt(modelRow, 4).toString());
                expiryField.setText(tableModel.getValueAt(modelRow, 5).toString());

                codeField.setEditable(false);
            }
        });

        // Add Button
        addButton.addActionListener(e -> {
            try {
                Medicine med = readMedicineFromForm();
                medicineService.add(med);
                refresh();
                clearForm();
                JOptionPane.showMessageDialog(this, "Medicine added successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Edit Button
        editButton.addActionListener(e -> {
            if (medicineTable.getSelectedRow() == -1) {
                JOptionPane.showMessageDialog(this, "Please select a medicine row to edit.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Medicine med = readMedicineFromForm();
                medicineService.update(med);
                refresh();
                clearForm();
                JOptionPane.showMessageDialog(this, "Medicine updated successfully.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Delete Button
        deleteButton.addActionListener(e -> {
            int selectedRow = medicineTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a medicine row to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this medicine?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String code = codeField.getText().trim();
                    medicineService.delete(code);
                    refresh();
                    clearForm();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Clear Button
        clearButton.addActionListener(e -> clearForm());
    }

    private void filterTable() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        }
    }

    private Medicine readMedicineFromForm() {
        String code = codeField.getText().trim();
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String priceStr = priceField.getText().trim();
        String qtyStr = quantityField.getText().trim();
        String expiryStr = expiryField.getText().trim();

        if (code.isEmpty() || name.isEmpty() || category.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty() || expiryStr.isEmpty()) {
            throw new IllegalArgumentException("All fields must be filled.");
        }

        double price;
        int quantity;
        LocalDate expiryDate;

        try {
            price = Double.parseDouble(priceStr);
            quantity = Integer.parseInt(qtyStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price and Quantity must be valid numbers.");
        }

        if (price < 0 || quantity < 0) {
            throw new IllegalArgumentException("Price and Quantity cannot be negative.");
        }

        try {
            expiryDate = LocalDate.parse(expiryStr, DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Expiry date must be in format yyyy-MM-dd.");
        }

        Medicine med = new Medicine();
        med.setCode(code);
        med.setName(name);
        med.setCategory(category);
        med.setPrice(price);
        med.setQuantity(quantity);
        med.setExpiryDate(expiryDate);
        return med;
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        quantityField.setText("");
        expiryField.setText("");
        codeField.setEditable(true);
        medicineTable.clearSelection();
    }

    public final void refresh() {
        tableModel.setRowCount(0);
        List<Medicine> medicines = medicineService.list();
        for (Medicine m : medicines) {
            tableModel.addRow(new Object[]{
                m.getCode(),
                m.getName(),
                m.getCategory(),
                m.getPrice(),
                m.getQuantity(),
                m.getExpiryDate() != null ? m.getExpiryDate().format(DATE_FMT) : ""
            });
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Medicine Management");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(950, 550);
            frame.setLocationRelativeTo(null);
            frame.add(new MedicinePanel(new AuthService()));
            frame.setVisible(true);
        });
    }
}

