package pharmacy.gui;

import java.awt.BorderLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MedicinePanel extends JPanel {
    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = new JButton("Search");
    private final JButton addButton = new JButton("Add");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Name", "Price", "Quantity", "Expiry"}, 0);
    private final JTable medicineTable = new JTable(tableModel);

    public MedicinePanel() {
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.add(new JLabel("Search:"));
        top.add(searchField);
        top.add(searchButton);

        JPanel bottom = new JPanel();
        bottom.add(addButton);
        bottom.add(editButton);
        bottom.add(deleteButton);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(medicineTable), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }
}