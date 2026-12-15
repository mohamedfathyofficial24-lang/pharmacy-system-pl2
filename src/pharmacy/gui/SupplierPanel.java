package pharmacy.gui;

import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.service.AuthService;
import pharmacy.service.SupplierService;
import pharmacy.service.MedicineService;
import pharmacy.model.Supplier;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierPanel extends JPanel {
    // =========== SERVICES SIDE ==============
    AuthService authService;
    SupplierService supplierService;
    MedicineService medicineService;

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

    JLabel suppliedByLabel = new JLabel("Medicines supplied by: (select a supplier)");

    DefaultListModel<Medicine> medicineListModel = new DefaultListModel<>();
    JList<Medicine> medicineList = new JList<>(medicineListModel);

    JComboBox<Medicine> medicineNameComboBox = new JComboBox<>();

    JLabel medicineNameLabel = new JLabel("Medicine: ");

    JButton addMedicineButton = new JButton("Add");
    JButton removeMedicineButton = new JButton("Remove");


    // =========== METHODS ==============

    private Supplier getSelectedSupplier() {
        int row = supplierTable.getSelectedRow();
        if (row == -1) return null;

        int id = (int) supplierModel.getValueAt(row, 0);
        return supplierService.findById(id);
    }

    private void clearSupplierForm() {
        nameTextField.setText("");
        companyTextField.setText("");
        phoneTextField.setText("");
    }

    private void renderSupplierTable() { // To rerender table after CRUD operations, or an empty search.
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

    private void renderSupplierTable(List<Supplier> suppliersList) { // Helper function for search function.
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

            Supplier s = getSelectedSupplier();
            renderMedicineList(s);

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
            renderSupplierTable();
        }
        else {
            renderSupplierTable(filteredSuppliers);
        }

    }

    void renderMedicineList(Supplier s){
        medicineListModel.clear();
        List<String> medicinesCodes = s.getMedicineCodes();
        for (String medicineCode: medicinesCodes){
            Medicine medicine = medicineService.findByCode(medicineCode);
            if (medicine != null) {
                medicineListModel.addElement(medicine);
            }
        }
    }

    void renderMedicineComboBox() {
        medicineNameComboBox.removeAllItems();
        for (Medicine medicine : medicineService.list()) {
            medicineNameComboBox.addItem(medicine);
        }
    }




    // =========== CONSTRUCTOR ==============
    public SupplierPanel(AuthService authService) {
        this(authService, new MedicineService(authService));
    }

    public SupplierPanel(AuthService authService, MedicineService medicineService) {
        this(authService, new SupplierService(authService, medicineService), medicineService);
    }

    // MainFrame passes the shared services so every panel sees the same lists
    public SupplierPanel(AuthService authService, SupplierService supplierService, MedicineService medicineService) {
        this.authService = authService;
        this.supplierService = supplierService;
        this.medicineService = medicineService;

        fillFormSelectedSupplier();
        renderSupplierTable();
        renderMedicineComboBox();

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
            try {
                supplierService.addSupplier(
                        nameTextField.getText(),
                        companyTextField.getText(),
                        phoneTextField.getText()
                );
                renderSupplierTable();
                clearSupplierForm();
            } catch (IllegalArgumentException | SecurityException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        });

        // UPDATE SUPPLIER
        updateButton.addActionListener(e -> {
            Supplier s = getSelectedSupplier();
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Select a supplier first.");
                return;
            }

            try {
                supplierService.updateSupplier(
                        s.getId(),
                        nameTextField.getText(),
                        companyTextField.getText(),
                        phoneTextField.getText()
                );
                renderSupplierTable();
                clearSupplierForm();
            } catch (IllegalArgumentException | SecurityException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        });

        // DELETE SUPPLIER

        deleteButton.addActionListener(e -> {
            Supplier s = getSelectedSupplier();
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Select a supplier first.");
                return;
            }
            try {
                supplierService.deleteSupplier(s.getId());
                renderSupplierTable();
            } catch (SecurityException ex) {
                Dialogs.error(this, ex.getMessage());
            }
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


        rightCenter.add(suppliedByLabel, BorderLayout.NORTH);
        rightCenter.add(new JScrollPane(medicineList), BorderLayout.CENTER);

        // --- right half (BOTTOM) ---

        rightBottom.setLayout(new BorderLayout(0, 8));
        rightBottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        //===============================

        JPanel medicineInfo = new JPanel(new GridLayout(1, 2, 8, 4));

        medicineInfo.add(medicineNameLabel);
        medicineInfo.add(medicineNameComboBox);
        //===============================

        addMedicineButton.addActionListener(e -> {
            Supplier s = getSelectedSupplier();
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Select a supplier first.");
                return;
            }
            Medicine medicineToAdd = (Medicine) medicineNameComboBox.getSelectedItem();
            try {
                if (medicineToAdd == null) return;
                supplierService.assignMedicine(s.getId(), medicineToAdd.getCode());
                renderMedicineList(s);
            } catch (IllegalArgumentException | SecurityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        removeMedicineButton.addActionListener(e -> {
            Supplier s = getSelectedSupplier();
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Select a Supplier First.");
                return;
            }
            Medicine selectedMedicine = medicineList.getSelectedValue();

            if (selectedMedicine == null){
                JOptionPane.showMessageDialog(this ,"Please select a medicine first.");
                return;
            }
            try {
                supplierService.removeMedicine(s.getId(), selectedMedicine.getCode());
                renderMedicineList(s);
            } catch (IllegalArgumentException | SecurityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        JPanel medicineButtons = new JPanel(new GridLayout(1, 2, 8, 4));
        medicineButtons.add(addMedicineButton);
        medicineButtons.add(removeMedicineButton);

        rightBottom.add(medicineInfo, BorderLayout.CENTER);
        rightBottom.add(medicineButtons, BorderLayout.SOUTH);



        // the tab is only shown with MANAGE_SUPPLIERS, but the buttons are switched off too (the service enforces it anyway)
        boolean canManage = authService.hasPermission(User.MANAGE_SUPPLIERS);
        addButton.setEnabled(canManage);
        updateButton.setEnabled(canManage);
        deleteButton.setEnabled(canManage);
        addMedicineButton.setEnabled(canManage);
        removeMedicineButton.setEnabled(canManage);

        // --- temporary colors ---
        /*
        leftTop.setBackground(Color.CYAN);
        leftLabelPanel.setBackground(Color.CYAN);
        searchRow.setBackground(Color.RED);
        leftCenter.setBackground(Color.GREEN);
        leftBottom.setBackground(Color.BLUE);
        rightTop.setBackground(Color.MAGENTA);
        rightCenter.setBackground(Color.ORANGE);
        rightBottom.setBackground(Color.YELLOW);
        */
    }

    /** Reloads the medicine dropdown (and the selected supplier's medicine list) after medicines changed. */
    public void refresh() {
        renderMedicineComboBox();
        Supplier s = getSelectedSupplier();
        if (s != null) {
            renderMedicineList(s);
        } else {
            medicineListModel.clear();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SupplierPanel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new SupplierPanel(new AuthService()));
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
        });
    }



}