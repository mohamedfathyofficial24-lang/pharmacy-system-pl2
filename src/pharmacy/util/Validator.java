package pharmacy.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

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

    // ---- R3-T6 helpers: each one returns the parsed value or throws a field-specific message ----

    /** the text must not be empty or spaces only; returns it trimmed. */
    public static String requireNonEmpty(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    /** a number above 0 (rejects letters, 0, negatives, NaN and Infinity). */
    public static double parsePositiveDouble(String field, String text) {
        String t = requireNonEmpty(field, text);
        try {
            double value = Double.parseDouble(t);
            if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0 || value > 1_000_000_000) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a positive number.");
        }
    }

    /** a whole number that is 0 or more (rejects letters, decimals, negatives and numbers too big for an int). */
    public static int parseNonNegativeInt(String field, String text) {
        String t = requireNonEmpty(field, text);
        try {
            int value = Integer.parseInt(t);
            if (value < 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number (0 or more).");
        }
    }

    /** a whole number above 0. */
    public static int parsePositiveInt(String field, String text) {
        int value = parseNonNegativeInt(field, text);
        if (value == 0) {
            throw new IllegalArgumentException(field + " must be a whole number above 0.");
        }
        return value;
    }

    /** a date written as yyyy-MM-dd. */
    public static LocalDate parseDate(String field, String text) {
        String t = requireNonEmpty(field, text);
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(field + " must be a valid date in the format yyyy-MM-dd.");
        }
    }
}
