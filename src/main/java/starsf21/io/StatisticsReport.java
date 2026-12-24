package starsf21.io;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Inventory;

/**
 * Produces the monthly statistics summary the client has to file.
 *
 * <p>The class only formats. Every number it prints comes from a method on
 * {@link Inventory}, which means the arithmetic can be unit tested without
 * writing a file and without a user interface. This is the split the stage 2
 * notes asked for: statistics are computed in the model and merely presented
 * here.</p>
 *
 * <p>Items are shown with a short descriptor rather than their full record, as
 * the client asked: enough to know which item it is, plus the one figure that
 * put it in the list.</p>
 */
public class StatisticsReport {

    /** How many items the year-estimate section lists. */
    public static final int YEAR_SPREAD_ITEMS = 3;

    private static final String RULE = "=".repeat(73);
    private static final String THIN_RULE = "-".repeat(73);
    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** The whole summary as one string. */
    public String build(Inventory inventory) {
        StringBuilder out = new StringBuilder();
        out.append(RULE).append(System.lineSeparator());
        out.append("STARS F21 - INVENTORY STATISTICS SUMMARY").append(System.lineSeparator());
        out.append("OCP auction house - collectibles department").append(System.lineSeparator());
        out.append("Generated ").append(LocalDateTime.now().format(STAMP))
                .append(System.lineSeparator());
        out.append(RULE).append(System.lineSeparator()).append(System.lineSeparator());

        appendTotals(out, inventory);
        appendOldestAndNewest(out, inventory);
        appendPriceExtremes(out, inventory);
        appendPriceSpread(out, inventory);
        appendConditions(out, inventory);
        appendYearSpread(out, inventory);

        out.append(RULE).append(System.lineSeparator());
        out.append("End of summary").append(System.lineSeparator());
        return out.toString();
    }

    /** Writes the summary to a file, creating folders if needed. */
    public void write(Inventory inventory, Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(path, build(inventory), StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------------

    private void appendTotals(StringBuilder out, Inventory inventory) {
        out.append("1. TOTAL NUMBER OF ITEMS IN INVENTORY").append(System.lineSeparator());
        out.append("   ").append(inventory.size())
                .append(inventory.size() == 1 ? " item" : " items")
                .append(System.lineSeparator());
        out.append("   Owners on file: ").append(inventory.getUniqueOwners().size())
                .append(System.lineSeparator());
        out.append(THIN_RULE).append(System.lineSeparator()).append(System.lineSeparator());
    }

    private void appendOldestAndNewest(StringBuilder out, Inventory inventory) {
        out.append("2. OLDEST AND NEWEST ITEMS").append(System.lineSeparator());
        out.append("   Four extremes are reported. The first two use the low and the high")
                .append(System.lineSeparator());
        out.append("   estimate; the last two use the computed middle estimate.")
                .append(System.lineSeparator());

        Optional<Collectible> oldest = inventory.getOldest();
        Optional<Collectible> newest = inventory.getNewest();
        Optional<Collectible> oldestByMiddle = inventory.getOldestByMiddleEstimate();
        Optional<Collectible> newestByMiddle = inventory.getNewestByMiddleEstimate();

        if (oldest.isEmpty() || newest.isEmpty()
                || oldestByMiddle.isEmpty() || newestByMiddle.isEmpty()) {
            out.append("   The inventory is empty, so there is no oldest or newest item.")
                    .append(System.lineSeparator());
            out.append(THIN_RULE).append(System.lineSeparator()).append(System.lineSeparator());
            return;
        }

        Collectible oldItem = oldest.get();
        out.append("   Oldest by low estimate    : ").append(describe(oldItem))
                .append(System.lineSeparator());
        out.append("      low ").append(oldItem.getYearEstimate().getLowEstimate())
                .append(", middle ").append(oldItem.getYearEstimate().getMiddleEstimate())
                .append(System.lineSeparator());

        Collectible newItem = newest.get();
        out.append("   Newest by high estimate   : ").append(describe(newItem))
                .append(System.lineSeparator());
        out.append("      high ").append(newItem.getYearEstimate().getHighEstimate())
                .append(", middle ").append(newItem.getYearEstimate().getMiddleEstimate())
                .append(System.lineSeparator());

        Collectible oldByMiddle = oldestByMiddle.get();
        out.append("   Oldest by middle estimate : ").append(describe(oldByMiddle))
                .append(System.lineSeparator());
        out.append("      middle ").append(oldByMiddle.getYearEstimate().getMiddleEstimate())
                .append(" (range ").append(oldByMiddle.getYearEstimate().getLowEstimate())
                .append(" to ").append(oldByMiddle.getYearEstimate().getHighEstimate())
                .append(")").append(System.lineSeparator());

        Collectible newByMiddle = newestByMiddle.get();
        out.append("   Newest by middle estimate : ").append(describe(newByMiddle))
                .append(System.lineSeparator());
        out.append("      middle ").append(newByMiddle.getYearEstimate().getMiddleEstimate())
                .append(" (range ").append(newByMiddle.getYearEstimate().getLowEstimate())
                .append(" to ").append(newByMiddle.getYearEstimate().getHighEstimate())
                .append(")").append(System.lineSeparator());

        out.append(THIN_RULE).append(System.lineSeparator()).append(System.lineSeparator());
    }

    private void appendPriceExtremes(StringBuilder out, Inventory inventory) {
        out.append("3. MOST AND LEAST EXPENSIVE ITEMS").append(System.lineSeparator());
        Optional<Collectible> most = inventory.getMostExpensive();
        Optional<Collectible> least = inventory.getLeastExpensive();

        if (most.isEmpty() || least.isEmpty()) {
            out.append("   The inventory is empty, so there are no prices to compare.")
                    .append(System.lineSeparator());
        } else {
            out.append("   Most expensive : ").append(describe(most.get()))
                    .append(" - ").append(most.get().formatStartingPrice())
                    .append(System.lineSeparator());
            out.append("   Least expensive: ").append(describe(least.get()))
                    .append(" - ").append(least.get().formatStartingPrice())
                    .append(System.lineSeparator());
        }
        out.append(THIN_RULE).append(System.lineSeparator()).append(System.lineSeparator());
    }

    private void appendPriceSpread(StringBuilder out, Inventory inventory) {
        out.append("4. AVERAGE AND STANDARD DEVIATION OF STARTING PRICES")
                .append(System.lineSeparator());
        BigDecimal average = inventory.getAverageStartingPrice();
        double deviation = inventory.getStartingPriceStandardDeviation();
        out.append("   Average            : ").append(Collectible.formatMoney(average))
                .append(System.lineSeparator());
        out.append("   Standard deviation : ").append(Collectible.formatMoney(
                        BigDecimal.valueOf(deviation).setScale(2, RoundingMode.HALF_UP)))
                .append(System.lineSeparator());
        out.append(THIN_RULE).append(System.lineSeparator()).append(System.lineSeparator());
    }

    private void appendConditions(StringBuilder out, Inventory inventory) {
        out.append("5. NUMBER OF ITEMS BY CONDITION").append(System.lineSeparator());
        Map<Condition, Integer> counts = inventory.getConditionBreakdown();
        for (Condition condition : Condition.values()) {
            out.append("   ").append(padRight(condition.getLabel(), 18))
                    .append(counts.get(condition))
                    .append(System.lineSeparator());
        }
        out.append(THIN_RULE).append(System.lineSeparator()).append(System.lineSeparator());
    }

    private void appendYearSpread(StringBuilder out, Inventory inventory) {
        out.append("6. ITEMS WITH THE TOP ").append(YEAR_SPREAD_ITEMS)
                .append(" DIFFERENCES IN YEAR ESTIMATES").append(System.lineSeparator());
        var items = inventory.getTopYearSpread(YEAR_SPREAD_ITEMS);
        if (items.isEmpty()) {
            out.append("   The inventory is empty, so there is nothing to rank.")
                    .append(System.lineSeparator());
        } else {
            int position = 1;
            for (Collectible item : items) {
                out.append("   ").append(position).append(". ").append(describe(item))
                        .append(System.lineSeparator());
                out.append("      years ").append(item.getYearEstimate().getLowEstimate())
                        .append(" to ").append(item.getYearEstimate().getHighEstimate())
                        .append(", spread ").append(item.getYearEstimate().getSpread())
                        .append(" years, middle estimate ")
                        .append(item.getYearEstimate().getMiddleEstimate())
                        .append(System.lineSeparator());
                position++;
            }
            if (items.size() < YEAR_SPREAD_ITEMS) {
                out.append("   (the inventory holds fewer than ")
                        .append(YEAR_SPREAD_ITEMS)
                        .append(" items, so all of them are listed)")
                        .append(System.lineSeparator());
            }
        }
        out.append(THIN_RULE).append(System.lineSeparator()).append(System.lineSeparator());
    }

    // ------------------------------------------------------------------

    private String describe(Collectible item) {
        return item.getId() + "  " + item.getShortDescriptor();
    }

    private String padRight(String text, int width) {
        StringBuilder padded = new StringBuilder(text);
        while (padded.length() < width) {
            padded.append(' ');
        }
        return padded.toString();
    }
}
