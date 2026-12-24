package starsf21.io;

/**
 * One problem found in one line of a data file.
 *
 * <p>Nothing is corrected when a record is bad: the whole record is set aside
 * and described here, so that the user can open the file and fix it the way
 * they want to. That is the behaviour the client asked for.</p>
 *
 * @param lineNumber the 1-based line in the file the record came from
 * @param rawLine    the original text of the line, so the user can find it
 * @param message    what is wrong with it
 */
public record ParseError(int lineNumber, String rawLine, String message) {

    @Override
    public String toString() {
        return "line " + lineNumber + ": " + message;
    }

    /** A two-line form for the problem list shown in the interface. */
    public String toDetailedString() {
        return "Line " + lineNumber + ": " + message
                + System.lineSeparator()
                + "    " + shorten(rawLine);
    }

    /** Long records are shortened on screen; the line number still finds them. */
    private String shorten(String text) {
        int limit = 96;
        return text.length() <= limit ? text : text.substring(0, limit) + "...";
    }
}
