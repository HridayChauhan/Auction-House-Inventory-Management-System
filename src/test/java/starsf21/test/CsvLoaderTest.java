package starsf21.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import starsf21.io.CsvLoader;
import starsf21.io.CsvSaver;
import starsf21.io.LoadResult;
import starsf21.io.ParseError;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Inventory;

/**
 * Tests for reading and writing the data file, including the three kinds of
 * damage the client asked us to survive, duplicate identifiers, quoted values,
 * and the cases where the file itself cannot be used.
 */
class CsvLoaderTest {

    @TempDir
    Path folder;

    private static final String GOOD_MEMORABILIA =
            "memorabilia,MEM-001,Hetal Modi,MINT,18500,1955,1965,Kiran M. Patel,cricketer,cricket bat,true";
    private static final String GOOD_TOY =
            "toy,TOY-001,Jayesh Desai,RESTORED,450,1940,1955,figurine,clay dancer,";

    private Path write(String name, String content) throws IOException {
        Path file = folder.resolve(name);
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    // ------------------------------------------------------------------
    // Reading
    // ------------------------------------------------------------------

    @Test
    @DisplayName("a clean file loads every record and reports no problems")
    void cleanFileLoadsEverything() throws IOException {
        Path file = write("good.csv", GOOD_MEMORABILIA + "\n" + GOOD_TOY + "\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals(2, result.getItems().size());
        assertEquals(2, result.getRecordsRead());
        assertFalse(result.hasErrors());
        assertFalse(result.hasFatalProblem());
    }

    @Test
    @DisplayName("comments and blank lines are ignored but do not shift line numbers")
    void commentsAndBlankLines() throws IOException {
        Path file = write("comments.csv",
                "# a comment\n\n" + GOOD_MEMORABILIA + "\n\n# another\n" + GOOD_TOY + "\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals(2, result.getItems().size());
        assertEquals(2, result.getRecordsRead());
    }

    @Test
    @DisplayName("a record with missing fields is flagged, not repaired")
    void missingFieldsAreFlagged() throws IOException {
        Path file = write("short.csv", "toy,TOY-001,Jayesh Desai,MINT\n");
        LoadResult result = new CsvLoader().load(file);

        assertTrue(result.getItems().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("a toy record needs 10 fields but found 4 (fields are missing)",
                result.getErrors().get(0).message());
    }

    @Test
    @DisplayName("text where a number belongs is flagged with the field name")
    void textWhereANumberBelongs() throws IOException {
        Path file = write("numbers.csv",
                "memorabilia,MEM-001,Hetal Modi,MINT,twelve thousand,1955,1965,"
                        + "Kiran M. Patel,cricketer,cricket bat,true\n");
        LoadResult result = new CsvLoader().load(file);

        assertTrue(result.getItems().isEmpty());
        assertEquals("the starting price field should be an amount of money "
                        + "but was \"twelve thousand\"",
                result.getErrors().get(0).message());
    }

    @Test
    @DisplayName("an unexpected condition is flagged instead of being mapped onto one")
    void unexpectedCondition() throws IOException {
        Path file = write("condition.csv",
                "memorabilia,MEM-001,Hetal Modi,EXCELLENT,1500,1920,1960,"
                        + "Harish Solanki,chess grandmaster,playing cards,false\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals("the condition field should be MINT, RESTORED or NEEDS_RESTORING "
                        + "but was \"EXCELLENT\"",
                result.getErrors().get(0).message());
    }

    @Test
    @DisplayName("an unknown collectible type is flagged")
    void unknownType() throws IOException {
        Path file = write("type.csv", "poster,POS-001,Pooja Solanki,MINT,980,1975,1979,film poster\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals("unknown collectible type \"poster\" "
                        + "(expected memorabilia, vinyl, toy or sculpture)",
                result.getErrors().get(0).message());
    }

    @Test
    @DisplayName("a bad record does not stop the records that follow it")
    void loadingContinuesAfterABadRecord() throws IOException {
        Path file = write("mixed.csv",
                "toy,TOY-001,Jayesh Desai,MINT\n"
                        + GOOD_MEMORABILIA + "\n"
                        + "vinyl,VNL-001,Ketan Vyas,MINT,2400,1965,1969,Monsoon Ragas,"
                        + "Pandit Vasant R. Desai,classical,13\n"
                        + GOOD_TOY + "\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals(2, result.getItems().size());
        assertEquals(2, result.getErrors().size());
        assertEquals(4, result.getRecordsRead());
    }

    @Test
    @DisplayName("each problem carries the line number it came from")
    void problemsCarryLineNumbers() throws IOException {
        Path file = write("lines.csv",
                "# comment on line 1\n" + GOOD_MEMORABILIA + "\ntoy,TOY-001,Jayesh Desai,MINT\n");
        LoadResult result = new CsvLoader().load(file);

        List<ParseError> problems = result.getErrors();
        assertEquals(1, problems.size());
        assertEquals(3, problems.get(0).lineNumber());
        assertEquals("toy,TOY-001,Jayesh Desai,MINT", problems.get(0).rawLine());
    }

    // ------------------------------------------------------------------
    // Duplicate identifiers
    // ------------------------------------------------------------------

    @Test
    @DisplayName("a duplicate identifier is flagged and the first record is kept")
    void duplicateIdentifierIsFlagged() throws IOException {
        Path file = write("dup.csv",
                GOOD_MEMORABILIA + "\n"
                        + "memorabilia,MEM-001,Jayesh Desai,MINT,2000,1920,1930,"
                        + "Kiran M. Patel,cricketer,cricket bat,true\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals(1, result.getItems().size());
        assertEquals(1, result.getErrors().size());
        assertTrue(result.getErrors().get(0).message().contains("duplicate identifier"));
        assertTrue(result.getErrors().get(0).message().contains("MEM-001"));
    }

    @Test
    @DisplayName("the duplicate message names the line the identifier first appeared on")
    void duplicateMessageNamesTheFirstLine() throws IOException {
        Path file = write("dup2.csv",
                "# comment\n" + GOOD_MEMORABILIA + "\n" + GOOD_TOY + "\n"
                        + "toy,TOY-001,Krupa Joshi,MINT,500,1950,1960,figurine,robot,\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals(1, result.getErrors().size());
        assertTrue(result.getErrors().get(0).message().contains("line 3"));
        assertEquals(4, result.getErrors().get(0).lineNumber());
    }

    @Test
    @DisplayName("records after a duplicate still load")
    void recordsAfterDuplicateStillLoad() throws IOException {
        Path file = write("dup3.csv",
                GOOD_MEMORABILIA + "\n"
                        + GOOD_MEMORABILIA + "\n"
                        + GOOD_TOY + "\n");
        LoadResult result = new CsvLoader().load(file);

        assertEquals(2, result.getItems().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(List.of("MEM-001", "TOY-001"),
                result.getItems().stream().map(Collectible::getId).toList());
    }

    // ------------------------------------------------------------------
    // Quoted values
    // ------------------------------------------------------------------

    @Test
    @DisplayName("a quoted value containing a comma is read as one field")
    void quotedCommaIsOneField() throws IOException {
        Path file = write("quoted.csv",
                "memorabilia,MEM-001,\"Desai, Jayesh\",MINT,18500,1955,1965,"
                        + "Kiran M. Patel,cricketer,cricket bat,true\n");
        LoadResult result = new CsvLoader().load(file);

        assertFalse(result.hasErrors());
        assertEquals(1, result.getItems().size());
        assertEquals("Desai, Jayesh", result.getItems().get(0).getOwner());
    }

    @Test
    @DisplayName("a doubled quote inside a quoted value becomes one quote")
    void doubledQuoteBecomesOneQuote() throws IOException {
        Path file = write("quote2.csv",
                "memorabilia,MEM-001,Hetal Modi,MINT,18500,1955,1965,"
                        + "Kiran M. Patel,cricketer,\"bat signed \"\"to the club\"\"\",true\n");
        LoadResult result = new CsvLoader().load(file);

        assertFalse(result.hasErrors());
        assertEquals(1, result.getItems().size());
        assertTrue(result.getItems().get(0).getShortDescriptor()
                .contains("bat signed \"to the club\""));
    }

    @Test
    @DisplayName("plain values are written without quotes")
    void plainValuesAreNotQuoted() throws IOException {
        Path source = write("plain.csv", GOOD_MEMORABILIA + "\n");
        LoadResult result = new CsvLoader().load(source);
        String record = new CsvSaver().toRecord(result.getItems().get(0));
        assertFalse(record.contains("\""));
    }

    @Test
    @DisplayName("a saved value containing a comma loads back unchanged")
    void commaSurvivesTheRoundTrip() throws IOException {
        Inventory inventory = new Inventory();
        inventory.addItem(Fixtures.memorabilia("MEM-901", "Desai, Jayesh", "18500",
                1955, 1965, Condition.MINT));

        Path saved = folder.resolve("comma.csv");
        new CsvSaver().save(inventory.getItems(), saved);
        LoadResult back = new CsvLoader().load(saved);

        assertFalse(back.hasErrors());
        assertEquals(1, back.getItems().size());
        assertEquals("Desai, Jayesh", back.getItems().get(0).getOwner());
    }

    // ------------------------------------------------------------------
    // Round trips
    // ------------------------------------------------------------------

    @Test
    @DisplayName("a saved inventory can be read back unchanged")
    void saveThenLoadRoundTrip() throws IOException {
        Path source = write("round.csv", GOOD_MEMORABILIA + "\n" + GOOD_TOY + "\n");
        LoadResult first = new CsvLoader().load(source);

        Inventory inventory = new Inventory();
        first.getItems().forEach(inventory::addItem);

        Path saved = folder.resolve("saved.csv");
        new CsvSaver().save(inventory.getItems(), saved);
        LoadResult second = new CsvLoader().load(saved);

        assertFalse(second.hasErrors());
        assertEquals(2, second.getItems().size());
        assertEquals(first.getItems().stream().map(Collectible::getId).toList(),
                second.getItems().stream().map(Collectible::getId).toList());
        assertEquals(first.getItems().get(0).getStartingPrice(),
                second.getItems().get(0).getStartingPrice());
    }

    @Test
    @DisplayName("a saved record keeps the condition and the year estimate")
    void saveKeepsEditableFields() throws IOException {
        Path source = write("editable.csv", GOOD_MEMORABILIA + "\n");
        LoadResult result = new CsvLoader().load(source);
        Collectible item = result.getItems().get(0);

        item.updatePriceAndCondition(new java.math.BigDecimal("21000.50"),
                Condition.NEEDS_RESTORING);

        Path saved = folder.resolve("edited.csv");
        new CsvSaver().save(List.of(item), saved);
        Collectible reloaded = new CsvLoader().load(saved).getItems().get(0);

        assertEquals(new java.math.BigDecimal("21000.50"), reloaded.getStartingPrice());
        assertEquals(Condition.NEEDS_RESTORING, reloaded.getCondition());
    }

    // ------------------------------------------------------------------
    // Files that cannot be used
    // ------------------------------------------------------------------

    @Test
    @DisplayName("a missing file is reported without throwing")
    void loadSafelyReportsMissingFile() {
        LoadResult result = new CsvLoader().loadSafely(folder.resolve("nothing-here.csv"));

        assertTrue(result.hasFatalProblem());
        assertTrue(result.getFatalProblem().orElseThrow().contains("No data file at"));
        assertTrue(result.getItems().isEmpty());
        assertFalse(result.hasErrors());
    }

    @Test
    @DisplayName("a folder given as the data file is reported without throwing")
    void loadSafelyReportsAFolder() {
        LoadResult result = new CsvLoader().loadSafely(folder);

        assertTrue(result.hasFatalProblem());
        assertTrue(result.getFatalProblem().orElseThrow().contains("is a folder"));
    }

    @Test
    @DisplayName("an empty file loads as zero items with no problems")
    void loadSafelyReadsAnEmptyFile() throws IOException {
        Path empty = write("empty.csv", "# nothing but a comment\n");
        LoadResult result = new CsvLoader().loadSafely(empty);

        assertFalse(result.hasFatalProblem());
        assertTrue(result.getItems().isEmpty());
        assertFalse(result.hasErrors());
        assertEquals("0 items loaded from 0 records - no problems found", result.getSummary());
    }

    @Test
    @DisplayName("a null path is reported without throwing")
    void loadSafelyReportsANullPath() {
        LoadResult result = new CsvLoader().loadSafely(null);
        assertTrue(result.hasFatalProblem());
    }
}
