package pharmacy.gui;

import java.awt.Component;
import javax.swing.JOptionPane;

/** one place for the three dialogs every panel needs, so messages look the same everywhere. */
public final class Dialogs {

    private Dialogs() {}

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /** returns true only if the user clicked Yes. */
    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** shown when a service refuses an action because of the user's role. */
    public static void notAllowed(Component parent) {
        error(parent, "You are not allowed to do this.");
    }
}
