package starsf21.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import starsf21.model.Collectible;

/**
 * Writes the inventory back out in the same format it was read from.
 *
 * <p>Reading and writing are deliberately kept in separate classes: the reader
 * has to cope with anything a user can type into a spreadsheet, while the
 * writer only ever produces text the reader is guaranteed to accept. Because
 * the writer emits exactly the column layout the factory expects, a saved file
 * can be loaded straight back in, which is what makes the "save" button safe to
 * press.</p>
 *
 * <p>Fields that contain a comma, a double quote or a newline are written
 * inside double quotes, with any internal quote doubled, which is the usual
 * convention for comma separated files. Without that, an owner called
 * "Desai, Jayesh" would be written as two fields and the record would come back
 * one field too long.</p>
 *
 * <p>The writer asks each item for its own storage values rather than
 * inspecting its type, so a new kind of collectible can be added without
 * touching this class.</p>
 */
public class CsvSaver {

    private static final String SEPARATOR = ",";

    /**
     * @param items the items to write, in the order they should appear
     * @param path  the file to write, overwritten if it exists
     * @return the number of records written
     * @throws IOException if the file cannot be written
     */
    public int save(List<Collectible> items, Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("# Stars F21 inventory export");
            writer.newLine();
            writer.write("# type,id,owner,condition,startingPrice,lowYear,highYear,type-specific fields");
            writer.newLine();
            for (Collectible item : items) {
                writer.write(toRecord(item));
                writer.newLine();
            }
        }
        return items.size();
    }

    /** One item as one CSV line. */
    public String toRecord(Collectible item) {
        List<String> fields = new ArrayList<>();
        fields.add(item.getTypeCode());
        fields.add(item.getId());
        fields.add(item.getOwner());
        fields.add(item.getCondition().name());
        fields.add(item.getStartingPrice().toPlainString());
        fields.add(String.valueOf(item.getYearEstimate().getLowEstimate()));
        fields.add(String.valueOf(item.getYearEstimate().getHighEstimate()));
        fields.addAll(item.getExtraFieldStorageValues());

        List<String> quoted = new ArrayList<>(fields.size());
        for (String field : fields) {
            quoted.add(quote(field));
        }
        return String.join(SEPARATOR, quoted);
    }

    /**
     * Wraps a field in double quotes when it contains a character that would
     * otherwise break the line, doubling any quote inside it.
     */
    private String quote(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
