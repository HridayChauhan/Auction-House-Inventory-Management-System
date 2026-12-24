package starsf21.io;

/**
 * Thrown when a single record in a data file cannot be turned into a
 * collectible.
 *
 * <p>The message is written for the person who has to fix the file: it names
 * the field and quotes the offending value. The line number is added by the
 * loader, which is the only class that knows where the record came from.</p>
 *
 * <p>This is a checked exception on purpose. Every caller has to decide what
 * to do with a bad record, and the decision the client asked for is: report it,
 * do not repair it.</p>
 */
public class RecordFormatException extends Exception {

    private static final long serialVersionUID = 1L;

    public RecordFormatException(String message) {
        super(message);
    }
}
