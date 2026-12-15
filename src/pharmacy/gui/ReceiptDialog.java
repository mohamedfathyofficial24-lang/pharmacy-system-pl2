package pharmacy.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import pharmacy.model.Invoice;

/** shows an invoice's receipt text in a read-only monospaced box (used by SalesPanel and ReportsPanel). */
public final class ReceiptDialog {

    private ReceiptDialog() {}

    public static void show(Component parent, Invoice invoice) {
        if (invoice == null) {
            return;
        }
        JTextArea area = new JTextArea(invoice.generateReceipt());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        area.setCaretPosition(0);

        java.awt.Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Receipt - Invoice #" + invoice.getId(), JDialog.ModalityType.APPLICATION_MODAL);
        JButton close = new JButton("Close");
        close.addActionListener(e -> dialog.dispose());

        JPanel south = new JPanel();
        south.add(close);

        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        dialog.add(south, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(close);
        dialog.setSize(440, 380);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
