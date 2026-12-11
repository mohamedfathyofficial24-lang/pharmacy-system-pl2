package pharmacy.gui;

import pharmacy.model.Medicine;
import pharmacy.service.SupplierService;
import pharmacy.model.Supplier;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierPanel extends JPanel {
    // =========== SERVICES SIDE ==============
    SupplierService supplierService = new SupplierService();

    // =========== LEFT SIDE ==============
    JLabel leftLabel = new JLabel("LEFT: Suppliers");
    JLabel searchLabel = new JLabel("Search: ");
    JTextField searchField = new JTextField(32);
    JButton searchButton = new JButton("Search");

    DefaultTableModel supplierModel = new DefaultTableModel(
            new Object[] {"ID", "Name", "Company", "Phone"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    JTable supplierTable = new JTable(supplierModel);

    JLabel nameLabel = new JLabel("Name: ");
    JLabel companyLabel = new JLabel("Company: ");
    JLabel phoneLabel = new JLabel("Phone: ");

    JTextField nameTextField = new JTextField(20);
    JTextField companyTextField = new JTextField(20);
    JTextField phoneTextField = new JTextField(20);


    // =========== RIGHT SIDE ==============
    JLabel rightLabel = new JLabel("RIGHT: Supplier's Medicine");


    // =========== METHODS ==============

    private void clearSupplierForm() {
        nameTextField.setText("");
        companyTextField.setText("");
        phoneTextField.setText("");
    }

    private void refreshSupplierTable() { // To rerender table after CRUD operations, or an empty search.
        supplierModel.setRowCount(0); // Clear existing rows

        for (Supplier s : supplierService.getAll()) {
            supplierModel.addRow(new Object[] {
                    s.getId(),
                    s.getName(),
                    s.getCompany(),
                    s.getPhone()
            });
        }
    }

    private void refreshSupplierTable(List<Supplier> suppliersList) { // Helper function for search function.
        supplierModel.setRowCount(0); // Clear existing rows

        for (Supplier s : suppliersList) {
            supplierModel.addRow(new Object[] {
                    s.getId(),
                    s.getName(),
                    s.getCompany(),
                    s.getPhone()
            });
        }
    }


    private void fillFormSelectedSupplier() {
        supplierTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = supplierTable.getSelectedRow();
            if (row == -1) {
                clearSupplierForm();
                return;
            }
            nameTextField.setText(
                    supplierModel.getValueAt(row, 1).toString()
            );
            companyTextField.setText(
                    supplierModel.getValueAt(row, 2).toString()
            );
            phoneTextField.setText(
                    supplierModel.getValueAt(row, 3).toString()
            );
        });
    }

    private void searchSuppliers(){
        String query = searchField.getText();
        List<Supplier> filteredSuppliers = new ArrayList<>();
        for (Supplier s: supplierService.getAll()){
            if (String.valueOf(s.getId()).equals(query) ||
                    s.getName().contains(query) ||
                    s.getCompany().contains(query)){
                filteredSuppliers.add(s);
            }
        }
        if (filteredSuppliers.isEmpty()){
            refreshSupplierTable();
        }
        else {
            refreshSupplierTable(filteredSuppliers);
        }

    }


    // =========== CONSTRUCTOR ==============
    public SupplierPanel() {
        fillFormSelectedSupplier();
        refreshSupplierTable();

        // --- the two halves ---
        JPanel leftPanel = new JPanel(new BorderLayout());
        JPanel rightPanel = new JPanel(new BorderLayout());

        // --- left regions ---
        JPanel leftTop = new JPanel(new GridLayout(2, 1));   // label row + search row
        JPanel leftCenter = new JPanel();                    // table goes here later
        JPanel leftBottom = new JPanel(new BorderLayout(0, 8));                    // form + buttons later

        // --- right regions ---
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.LEFT));  // label
        JPanel rightCenter = new JPanel();                   // medicine list later
        JPanel rightBottom = new JPanel();                   // dropdown + buttons later

        // --- rows inside leftTop ---
        JPanel leftLabelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // --- assemble the window: two halves ---
        setLayout(new GridLayout(1, 2));
        add(leftPanel);
        add(rightPanel);

        // --- left half  ---
        leftPanel.add(leftTop, BorderLayout.NORTH);
        leftPanel.add(leftCenter, BorderLayout.CENTER);
        leftPanel.add(leftBottom, BorderLayout.SOUTH);

        // --- left half (TOP) ---
        leftTop.add(leftLabelPanel);
        leftTop.add(searchRow);
        leftLabelPanel.add(leftLabel);
        searchRow.add(searchLabel);
        searchRow.add(searchField);
        searchRow.add(searchButton);

        searchButton.addActionListener(e -> {
            searchSuppliers();
        });

        // --- left half (CENTER) ---

        leftCenter.setLayout(new BorderLayout(0, 8));
        leftCenter.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        leftCenter.add(new JScrollPane(supplierTable), BorderLayout.CENTER);

        // --- left half (BOTTOM) ---

        leftBottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));



        JPanel leftBottomUpperHalf = new JPanel(new GridLayout(3, 2, 8, 4)); // rows, columns, gaps
        JPanel leftBottomLowerHalf = new JPanel(new GridLayout(1, 4, 8, 4));

        leftBottomUpperHalf.add(nameLabel);
        leftBottomUpperHalf.add(nameTextField);
        leftBottomUpperHalf.add(companyLabel);
        leftBottomUpperHalf.add(companyTextField);
        leftBottomUpperHalf.add(phoneLabel);
        leftBottomUpperHalf.add(phoneTextField);

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        leftBottomLowerHalf.add(addButton);
        leftBottomLowerHalf.add(updateButton);
        leftBottomLowerHalf.add(deleteButton);
        leftBottomLowerHalf.add(clearButton);

        leftBottom.add(leftBottomUpperHalf, BorderLayout.NORTH);
        leftBottom.add(leftBottomLowerHalf, BorderLayout.SOUTH);

        //============================================================
        // ADD SUPPLIER
        addButton.addActionListener(e -> {
            supplierService.addSupplier(
                    nameTextField.getText(),
                    companyTextField.getText(),
                    phoneTextField.getText()
            );
            refreshSupplierTable();
            clearSupplierForm();
        });

        // UPDATE SUPPLIER
        updateButton.addActionListener(e -> {
            int row = supplierTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a supplier first.");
                return;
            }
            int id = (int)supplierModel.getValueAt(row, 0);

            supplierService.updateSupplier(
                    id,
                    nameTextField.getText(),
                    companyTextField.getText(),
                    phoneTextField.getText()
            );
            refreshSupplierTable();
            clearSupplierForm();
        });

        // DELETE SUPPLIER

        deleteButton.addActionListener(e -> {
            int row = supplierTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a supplier first.");
                return;
            }
            int id = (int)supplierModel.getValueAt(row, 0);
            supplierService.deleteSupplier(id);
            refreshSupplierTable();
        });

        // CLEAR SUPPLIER FORM
        clearButton.addActionListener(e -> clearSupplierForm());


        //============================================================


        // --- right half ---
        rightPanel.add(rightTop, BorderLayout.NORTH);
        rightPanel.add(rightCenter, BorderLayout.CENTER);
        rightPanel.add(rightBottom, BorderLayout.SOUTH);

        // --- right half (TOP) ---

        rightTop.add(rightLabel);

        // --- right half (CENTER) ---
        rightCenter.setLayout(new BorderLayout(0, 8));
        rightCenter.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel suppliedByLabel = new JLabel("Medicines supplied by: (select a supplier)");

        DefaultListModel<Medicine> medicineListModel = new DefaultListModel<>();
        JList<Medicine> medicineList = new JList<>(medicineListModel);

        rightCenter.add(suppliedByLabel, BorderLayout.NORTH);
        rightCenter.add(new JScrollPane(medicineList), BorderLayout.CENTER);

        // --- right half (BOTTOM) ---

        rightBottom.setLayout(new BorderLayout(0, 8));
        rightBottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JComboBox<Medicine> medicineCombo = new JComboBox<>();
        //===============================
        JLabel supplierIdLabel = new JLabel("Supplier ID: ");
        JLabel medicineNameLabel = new JLabel("Medicine Name: ");
        JLabel medicineCodeLabel = new JLabel("Medicine Code: ");


        JTextField supplierIdTextField = new JTextField(20);
        JTextField medicineNameTextField = new JTextField(20);
        JTextField medicineCodeTextField = new JTextField(20);

        JPanel medicineInfo = new JPanel(new GridLayout(3, 2, 8, 4)); // rows, columns, gaps

        medicineInfo.add(supplierIdLabel);
        medicineInfo.add(supplierIdTextField);
        medicineInfo.add(medicineNameLabel);
        medicineInfo.add(medicineNameTextField);
        medicineInfo.add(medicineCodeLabel);
        medicineInfo.add(medicineCodeTextField);
        //===============================
        JButton addMedicineButton = new JButton("Add");
        JButton removeMedicineButton = new JButton("Remove");

        JPanel medicineButtons = new JPanel(new GridLayout(1, 2, 8, 4));
        medicineButtons.add(addMedicineButton);
        medicineButtons.add(removeMedicineButton);

        rightBottom.add(medicineCombo, BorderLayout.NORTH);
        rightBottom.add(medicineInfo, BorderLayout.CENTER);
        rightBottom.add(medicineButtons, BorderLayout.SOUTH);



        // --- temporary colors ---
        leftTop.setBackground(Color.CYAN);
        leftLabelPanel.setBackground(Color.CYAN);
        searchRow.setBackground(Color.RED);
        leftCenter.setBackground(Color.GREEN);
        leftBottom.setBackground(Color.BLUE);
        rightTop.setBackground(Color.MAGENTA);
        rightCenter.setBackground(Color.ORANGE);
        rightBottom.setBackground(Color.YELLOW);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SupplierPanel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new SupplierPanel());
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
        });
    }



}