package pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import pharmacy.model.User;
import pharmacy.service.AuthService;
import pharmacy.service.UserService;
import pharmacy.storage.DataFileException;

/**
 * admin screen for managing users: table, form, Add / Update / Delete / Clear and a search box.
 * calls UserService and shows the result basically the GUI(pronounced as goo-ey) extension of UserService.
 */

public class UserPanel extends JPanel {
    private static final String[] ROLES = {"Admin", "Pharmacist", "Employee"};

    private final AuthService authService;
    private final UserService userService;

    private final JTextField searchField = new JTextField(20);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Name", "Username", "Phone", "Role"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // the table is read-only, editing is done through the form ofc
        }
    };
    private final JTable userTable = new JTable(tableModel);

    private final JTextField nameField = new JTextField(15);
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JTextField phoneField = new JTextField(15);
    private final JComboBox<String> roleBox = new JComboBox<>(ROLES);

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear"); //so in r1-t6 that mohammed did what i wanted is stubs for these buttons so we won't redo them every time we work on the GUI but he didn't so welp it is fine Ig

    public UserPanel(AuthService authService) {
        this.authService = authService;
        this.userService = new UserService(authService);

        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildSearchPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        connectEvents();

        // the tab is only shown with MANAGE_USERS, but the buttons are switched off too (the service enforces it anyway)
        boolean canManage = authService.hasPermission(User.MANAGE_USERS);
        addButton.setEnabled(canManage);
        updateButton.setEnabled(canManage);
        deleteButton.setEnabled(canManage);

        refreshTable();
    }

    // making the layout

    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.add(new JLabel("Search (name or username):"));
        panel.add(searchField);
        return panel;
    }

    private JScrollPane buildTablePanel() {
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setReorderingAllowed(false);
        userTable.getColumnModel().getColumn(0).setMaxWidth(60);
        return new JScrollPane(userTable);
    }

    private JPanel buildBottomPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Name:", nameField, "Username:", usernameField);

        JLabel hint = new JLabel("(empty = keep current)");
        hint.setForeground(Color.GRAY);
        JPanel passwordCell = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        passwordCell.add(passwordField);
        passwordCell.add(hint);

        c.gridy = 1;
        c.gridx = 0;
        form.add(new JLabel("Password:"), c);
        c.gridx = 1;
        form.add(passwordCell, c);
        c.gridx = 2;
        form.add(new JLabel("Phone:"), c);
        c.gridx = 3;
        form.add(phoneField, c);

        c.gridy = 2;
        c.gridx = 0;
        form.add(new JLabel("Role:"), c);
        c.gridx = 1;
        form.add(roleBox, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        return bottom;
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label1, JTextField field1, String label2, JTextField field2) {
        c.gridy = row;
        c.gridx = 0;
        form.add(new JLabel(label1), c);
        c.gridx = 1;
        form.add(field1, c);
        c.gridx = 2;
        form.add(new JLabel(label2), c);
        c.gridx = 3;
        form.add(field2, c);
    }

    //events

    private void connectEvents() {
        // Search as you type so it appears responsive and wow DocumentListener has all of these listeners for change i just override them and make them refreshTable
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        });

        // clicking a row fills the form (selecting)
        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && userTable.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        addButton.addActionListener(e -> handleAdd());
        updateButton.addActionListener(e -> handleUpdate());
        deleteButton.addActionListener(e -> handleDelete());
        clearButton.addActionListener(e -> clearForm());
    }

    private void handleAdd() {
        try {
            User user = UserService.createUser((String) roleBox.getSelectedItem(), 0, nameField.getText(), phoneField.getText(), usernameField.getText(), new String(passwordField.getPassword()));
            userService.add(user);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException | DataFileException | SecurityException ex) {
            showError(ex.getMessage()); //catch either exception and throw
        }
    }

    private void handleUpdate() {
        int id = selectedId();
        if (id == -1) { //id = -1 means no user is selected
            showError("Select a user from the table first.");
            return;
        }
        try {
            userService.update(id, nameField.getText(), phoneField.getText(), usernameField.getText(), new String(passwordField.getPassword()), (String) roleBox.getSelectedItem());
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException | DataFileException | SecurityException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDelete() {
        int id = selectedId();
        if (id == -1) {
            showError("Select a user from the table first.");
            return;
        }
        String username = (String) tableModel.getValueAt(userTable.getSelectedRow(), 2);
        int answer = JOptionPane.showConfirmDialog(this, "Delete the user \"" + username + "\"?", "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            userService.delete(id, authService.getCurrentUser());
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException | DataFileException | SecurityException ex) {
            showError(ex.getMessage());
        }
    }

    // ---------------------------------------------------------- helpers

    /** reloads the table with the users that match the search box. */
    private void refreshTable() {
        tableModel.setRowCount(0);
        List<User> users;
        try {
            users = userService.search(searchField.getText());
        } catch (SecurityException ex) {
            showError(ex.getMessage());
            return;
        }
        for (User u : users) {
            tableModel.addRow(new Object[] {u.getId(), u.getName(), u.getUsername(),
                    u.getPhone(), u.getRole()});
        }
    }

    private void fillFormFromSelectedRow() {
        int row = userTable.getSelectedRow();
        nameField.setText((String) tableModel.getValueAt(row, 1));
        usernameField.setText((String) tableModel.getValueAt(row, 2));
        phoneField.setText((String) tableModel.getValueAt(row, 3));
        roleBox.setSelectedItem(tableModel.getValueAt(row, 4));
        passwordField.setText("");   // the password is never shown i study cybersecurity after all lol
    }

    private void clearForm() {
        userTable.clearSelection();
        nameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        phoneField.setText("");
        roleBox.setSelectedIndex(0);
    }

    /** Id of the selected row, or -1 if nothing is selected. */
    private int selectedId() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
