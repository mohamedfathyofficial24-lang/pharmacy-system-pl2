package pharmacy.util;

/**
 * shared input checks. all methods throw IllegalArgumentException with a message
 * that gets showen to the user (the panels show it in a dialog (hopefully)).
 */
public class Validator {

    private Validator() {}   // only static helpers, no object

    /**
     * text that will be saved in a data file mustn't be empty and must not contain
     * '|' (the file separator, FileManager would silently replace it with a space).
     */
    public static void requireText(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        if (value.contains("|")) {
            throw new IllegalArgumentException(field + " cannot contain the | character."); //can't eneter your name like "Ziyad|Abdeldayem" it has to be "Ziyad Abdeldayem"
        }
    }
}
