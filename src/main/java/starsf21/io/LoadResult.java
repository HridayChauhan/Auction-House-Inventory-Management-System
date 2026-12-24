package starsf21.io;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import starsf21.model.Collectible;

/**
 * The outcome of loading one data file: what was understood, what was not, and
 * whether the file could be opened at all.
 *
 * <p>All three are kept. A file with three bad lines out of thirty still gives
 * the client twenty-seven usable items, and the three problems are listed so
 * they can be fixed. Returning only the items, or throwing on the first bad
 * line, would lose that.</p>
 *
 * <p>A file that cannot be opened is a different case from a file with bad
 * records, so it is reported separately: the items are empty, the problem list
 * is empty, and {@link #getFatalProblem()} says what went wrong with the file
 * itself.</p>
 */
public final class LoadResult {

    private final List<Collectible> items;
    private final List<ParseError> errors;
    private final int recordsRead;
    private final String fatalProblem;

    public LoadResult(List<Collectible> items, List<ParseError> errors, int recordsRead) {
        this(items, errors, recordsRead, null);
    }

    public LoadResult(List<Collectible> items, List<ParseError> errors, int recordsRead,
                      String fatalProblem) {
        this.items = List.copyOf(items);
        this.errors = List.copyOf(errors);
        this.recordsRead = recordsRead;
        this.fatalProblem = fatalProblem;
    }

    /** The items that were read successfully, in file order. */
    public List<Collectible> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** The records that could not be read, in file order. */
    public List<ParseError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /** How many non-blank, non-comment lines the file contained. */
    public int getRecordsRead() {
        return recordsRead;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /** True when the file itself could not be opened, read, or was not a file. */
    public boolean hasFatalProblem() {
        return fatalProblem != null;
    }

    /** Why the file could not be used, when that is the case. */
    public Optional<String> getFatalProblem() {
        return Optional.ofNullable(fatalProblem);
    }

    /** One line the user can read at a glance, e.g. for a status bar. */
    public String getSummary() {
        if (hasFatalProblem()) {
            return fatalProblem;
        }
        StringBuilder summary = new StringBuilder();
        summary.append(items.size())
                .append(items.size() == 1 ? " item" : " items")
                .append(" loaded from ")
                .append(recordsRead)
                .append(recordsRead == 1 ? " record" : " records");
        if (errors.isEmpty()) {
            summary.append(" - no problems found");
        } else {
            summary.append(" - ")
                    .append(errors.size())
                    .append(errors.size() == 1 ? " record" : " records")
                    .append(" flagged");
        }
        return summary.toString();
    }
}
