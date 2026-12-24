package starsf21.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import starsf21.model.Collectible;

/**
 * Reads a comma separated data file into collectibles.
 *
 * <p>The class does four things and no more: it checks that the file can be
 * used, it walks the file line by line, it splits each line into fields, and it
 * hands each record to the {@link CollectibleFactory}. Everything about what a
 * collectible <em>is</em> lives in the model, everything about what a field
 * <em>means</em> lives in the factory, and everything about what a line
 * <em>looks like</em> lives here. That split is what keeps the three concerns
 * testable on their own.</p>
 *
 * <p>A bad record never stops the load. It is described in a
 * {@link ParseError} and the reader moves on to the next line, so one broken
 * row in a file of three hundred still yields the other two hundred and
 * ninety-nine items. The same applies to a record that repeats an identifier
 * already used earlier in the file: the first one wins and the second is
 * flagged.</p>
 */
public class CsvLoader {

    private static final String SEPARATOR = ",";
    private static final String QUOTE = "\"";
    private static final String COMMENT_PREFIX = "#";

    /**
     * Reads a file, and reports a problem with the file itself by throwing.
     *
     * @param path the file to read
     * @return the items that were understood, and the problems found
     * @throws IOException if the file cannot be opened or read at all
     */
    public LoadResult load(Path path) throws IOException {
        List<Collectible> items = new ArrayList<>();
        List<ParseError> errors = new ArrayList<>();
        Map<String, Integer> firstSeen = new HashMap<>();
        int recordsRead = 0;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || line.trim().startsWith(COMMENT_PREFIX)) {
                    continue;
                }
                recordsRead++;
                try {
                    Collectible candidate = CollectibleFactory.create(split(line));
                    Integer earlierLine = firstSeen.putIfAbsent(candidate.getId(), lineNumber);
                    if (earlierLine != null) {
                        errors.add(new ParseError(lineNumber, line,
                                "duplicate identifier \"" + candidate.getId()
                                        + "\", already used on line " + earlierLine));
                        continue;
                    }
                    items.add(candidate);
                } catch (RecordFormatException e) {
                    errors.add(new ParseError(lineNumber, line, e.getMessage()));
                }
            }
        }
        return new LoadResult(items, errors, recordsRead);
    }

    /**
     * Reads a file and never throws.
     *
     * <p>Used by the entry point so that a missing file, a folder given by
     * mistake, an unreadable file or a disk error becomes a message in the
     * window rather than a stack trace on the console.</p>
     *
     * @param path the file to read, which may be null, missing or unusable
     * @return an empty result with a fatal problem when the file cannot be used
     */
    public LoadResult loadSafely(Path path) {
        if (path == null) {
            return fatal("No data file was given.");
        }
        if (!Files.exists(path)) {
            return fatal("No data file at " + path.toAbsolutePath()
                    + ". Starting with an empty inventory.");
        }
        if (Files.isDirectory(path)) {
            return fatal(path.toAbsolutePath() + " is a folder, not a data file. "
                    + "Starting with an empty inventory.");
        }
        if (!Files.isReadable(path)) {
            return fatal("The data file cannot be read: " + path.toAbsolutePath()
                    + ". Starting with an empty inventory.");
        }
        try {
            return load(path);
        } catch (IOException e) {
            return fatal("The data file could not be read: " + e.getMessage()
                    + ". Starting with an empty inventory.");
        }
    }

    private LoadResult fatal(String message) {
        return new LoadResult(List.of(), List.of(), 0, message);
    }

    /**
     * Splits one line into trimmed fields, respecting double quotes.
     *
     * <p>A field that contains a comma, a quote or a newline is written by
     * {@link CsvSaver} inside double quotes, and a quote inside such a field is
     * doubled. This method undoes that, so a name written "Desai, Jayesh" comes
     * back as one field rather than two.</p>
     *
     * <p>Trailing empty fields are kept, so a record that ends with a missing
     * value is reported as a missing value rather than quietly arriving one
     * field short.</p>
     */
    private String[] split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (inQuotes) {
                if (character == '"') {
                    boolean doubled = i + 1 < line.length() && line.charAt(i + 1) == '"';
                    if (doubled) {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(character);
                }
            } else if (character == '"') {
                inQuotes = true;
            } else if (character == ',') {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        fields.add(current.toString().trim());
        return fields.toArray(new String[0]);
    }
}
