package starsf21.io;

import java.math.BigDecimal;
import starsf21.model.Condition;

/**
 * Turns the text of one CSV field into a value, or explains why it cannot.
 *
 * <p>All the coercion in the program happens here, so there is one place to
 * look when a file is rejected, and one place to change if the file format
 * changes. Each method takes the name of the field so that the error message
 * can say "the starting price field" rather than "field 4".</p>
 *
 * <p>No method repairs anything. A value that is not what it should be is
 * rejected, never guessed at: if a price says "twelve thousand" the user is
 * told, and they decide what the number should have been.</p>
 */
public final class FieldParsers {

    private FieldParsers() {
        // utility class
    }

    /** Required text: the field must be present and not blank. */
    public static String text(String raw, String fieldName) throws RecordFormatException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new RecordFormatException("the " + fieldName + " field is empty");
        }
        return raw.trim();
    }

    /** Optional text: blank is allowed and becomes an empty string. */
    public static String optionalText(String raw) {
        return raw == null ? "" : raw.trim();
    }

    /** A whole number, e.g. a year. */
    public static int integer(String raw, String fieldName) throws RecordFormatException {
        String value = text(raw, fieldName);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RecordFormatException(
                    "the " + fieldName + " field should be a whole number but was \"" + value + "\"");
        }
    }

    /** A decimal number, e.g. a height in centimetres. */
    public static double decimal(String raw, String fieldName) throws RecordFormatException {
        String value = text(raw, fieldName);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new RecordFormatException(
                    "the " + fieldName + " field should be a number but was \"" + value + "\"");
        }
    }

    /** An amount of money, which must not be negative. */
    public static BigDecimal money(String raw, String fieldName) throws RecordFormatException {
        String value = text(raw, fieldName);
        BigDecimal amount;
        try {
            amount = new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new RecordFormatException(
                    "the " + fieldName + " field should be an amount of money but was \"" + value + "\"");
        }
        if (amount.signum() < 0) {
            throw new RecordFormatException(
                    "the " + fieldName + " field should not be negative but was \"" + value + "\"");
        }
        return amount;
    }

    /** A true/false flag, written as true or false. */
    public static boolean flag(String raw, String fieldName) throws RecordFormatException {
        String value = text(raw, fieldName);
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw new RecordFormatException(
                "the " + fieldName + " field should be true or false but was \"" + value + "\"");
    }

    /**
     * One of the fixed condition values. The file must use the constant names
     * MINT, RESTORED or NEEDS_RESTORING; anything else, including "mint
     * condition" or "excellent", is reported rather than mapped onto the
     * nearest value.
     */
    public static Condition condition(String raw, String fieldName) throws RecordFormatException {
        String value = text(raw, fieldName);
        try {
            return Condition.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RecordFormatException(
                    "the " + fieldName + " field should be MINT, RESTORED or NEEDS_RESTORING but was \""
                            + value + "\"");
        }
    }
}
