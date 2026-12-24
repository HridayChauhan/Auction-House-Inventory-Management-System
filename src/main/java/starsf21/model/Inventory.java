package starsf21.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The collection of everything the auction house currently holds.
 *
 * <p>This class is the single place where questions about the collection as a
 * whole are answered: how many items there are, which is the oldest, which is
 * the most expensive, what the owners are, and so on. Keeping those questions
 * here means the interface and the statistics writer stay thin, and it means
 * the answers can be unit tested without a user interface or a file.</p>
 *
 * <p>Items are held in an {@link ArrayList} because, as the client put it, we
 * do not know for sure how many items there will be. A fixed-size array would
 * force us either to cap the inventory or to write our own grow-and-copy code;
 * the list does that for us.</p>
 *
 * <p>Identifiers are unique. The client uses them internally to label and store
 * items, so a second item claiming an identifier that is already taken is
 * rejected rather than allowed to shadow the first.</p>
 *
 * <p>Queries that ask for "an item" return {@link Optional} rather than
 * {@code null}, because an empty inventory genuinely has no oldest item and the
 * caller should be made to deal with that.</p>
 */
public class Inventory {

    private final List<Collectible> items = new ArrayList<>();
    private final Set<String> identifiers = new LinkedHashSet<>();

    /**
     * Adds an item.
     *
     * @throws IllegalArgumentException if the item is null, or if its
     *                                  identifier is already in the inventory
     */
    public void addItem(Collectible collectible) {
        if (collectible == null) {
            throw new IllegalArgumentException("cannot add a null collectible");
        }
        if (identifiers.contains(collectible.getId())) {
            throw new IllegalArgumentException(
                    "duplicate identifier \"" + collectible.getId() + "\"");
        }
        items.add(collectible);
        identifiers.add(collectible.getId());
    }

    /** True when an item with this identifier is already in the inventory. */
    public boolean containsIdentifier(String id) {
        return id != null && identifiers.contains(id);
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** A read-only view of the items, in the order they were added. */
    public List<Collectible> getItems() {
        return Collections.unmodifiableList(items);
    }

    // ------------------------------------------------------------------
    // Oldest and newest, by low and high estimate
    // ------------------------------------------------------------------

    /**
     * The oldest item: the one with the lowest low estimate.
     *
     * <p>Stage 3 asks for the oldest item to be found using the low estimate,
     * which is the cautious reading: an item that might be from 1620 is the
     * oldest candidate in the catalogue.</p>
     */
    public Optional<Collectible> getOldest() {
        return items.stream().min(byLowEstimateThenId());
    }

    /**
     * The newest item: the one with the highest high estimate, so an item that
     * might be as recent as 1998 counts as the newest.
     */
    public Optional<Collectible> getNewest() {
        return items.stream()
                .sorted(Comparator
                        .comparingInt((Collectible item) -> item.getYearEstimate().getHighEstimate())
                        .reversed()
                        .thenComparing(Collectible::getId))
                .findFirst();
    }

    // ------------------------------------------------------------------
    // Oldest and newest, by middle estimate
    //
    // Stage 3 also asks for the extremes to be shown "using a computed middle
    // estimate too". These two queries answer that reading, and they are kept
    // separate from the low and high queries above so that neither result can
    // be mistaken for the other.
    // ------------------------------------------------------------------

    /** The item with the lowest middle estimate. */
    public Optional<Collectible> getOldestByMiddleEstimate() {
        return items.stream().min(byMiddleEstimateThenId());
    }

    /** The item with the highest middle estimate. */
    public Optional<Collectible> getNewestByMiddleEstimate() {
        return items.stream()
                .sorted(Comparator
                        .comparingInt((Collectible item) -> item.getYearEstimate().getMiddleEstimate())
                        .reversed()
                        .thenComparing(Collectible::getId))
                .findFirst();
    }

    // ------------------------------------------------------------------
    // Prices
    // ------------------------------------------------------------------

    /** The item with the highest starting price. */
    public Optional<Collectible> getMostExpensive() {
        return items.stream()
                .sorted(Comparator
                        .comparing(Collectible::getStartingPrice)
                        .reversed()
                        .thenComparing(Collectible::getId))
                .findFirst();
    }

    /** The item with the lowest starting price. */
    public Optional<Collectible> getLeastExpensive() {
        return items.stream().min(byPriceThenId());
    }

    /** The average starting price, to two decimal places, or zero when empty. */
    public BigDecimal getAverageStartingPrice() {
        if (items.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (Collectible item : items) {
            sum = sum.add(item.getStartingPrice());
        }
        return sum.divide(BigDecimal.valueOf(items.size()), 2, RoundingMode.HALF_UP);
    }

    /**
     * The population standard deviation of the starting prices, or zero when
     * empty.
     *
     * <p>The population form (dividing by n rather than n-1) is used because
     * the inventory is the whole population of items on offer, not a sample of
     * it.</p>
     */
    public double getStartingPriceStandardDeviation() {
        if (items.isEmpty()) {
            return 0.0;
        }
        double mean = 0.0;
        for (Collectible item : items) {
            mean += item.getStartingPrice().doubleValue();
        }
        mean = mean / items.size();

        double sumOfSquares = 0.0;
        for (Collectible item : items) {
            double difference = item.getStartingPrice().doubleValue() - mean;
            sumOfSquares += difference * difference;
        }
        return Math.sqrt(sumOfSquares / items.size());
    }

    // ------------------------------------------------------------------
    // Owners and conditions
    // ------------------------------------------------------------------

    /**
     * Every distinct owner, in the order they first appear in the inventory.
     *
     * <p>Comparison ignores case and surrounding spaces, so "Hetal Modi" and
     * "hetal modi" are one owner, and the spelling that appears first is the
     * one returned.</p>
     */
    public Set<String> getUniqueOwners() {
        Map<String, String> firstSpelling = new LinkedHashMap<>();
        for (Collectible item : items) {
            String owner = item.getOwner().trim();
            firstSpelling.putIfAbsent(owner.toLowerCase(Locale.ROOT), owner);
        }
        return new LinkedHashSet<>(firstSpelling.values());
    }

    /**
     * How many items are in each condition. Every condition is present in the
     * result, with a count of zero if no item has it, so the statistics file
     * always has the same three lines.
     */
    public Map<Condition, Integer> getConditionBreakdown() {
        Map<Condition, Integer> counts = new EnumMap<>(Condition.class);
        for (Condition condition : Condition.values()) {
            counts.put(condition, 0);
        }
        for (Collectible item : items) {
            counts.merge(item.getCondition(), 1, Integer::sum);
        }
        return counts;
    }

    // ------------------------------------------------------------------
    // Ranking and ordering
    // ------------------------------------------------------------------

    /**
     * The items whose low and high year estimates are furthest apart, largest
     * spread first.
     *
     * <p>This is the figure the client cares about most: a wide spread means
     * the auction house is unsure of the item's age, which is exactly the sort
     * of thing an audit is meant to surface. Ties are broken by identifier so
     * that the same inventory always produces the same list, which matters
     * because the result goes into a legally reviewed audit trail.</p>
     *
     * @param howMany how many items to return; fewer are returned when the
     *                inventory holds fewer items than that
     */
    public List<Collectible> getTopYearSpread(int howMany) {
        if (howMany <= 0) {
            return List.of();
        }
        return items.stream()
                .sorted(Comparator
                        .comparingInt((Collectible item) -> item.getYearEstimate().getSpread())
                        .reversed()
                        .thenComparing(Collectible::getId))
                .limit(howMany)
                .toList();
    }

    /** A copy of the items in the given order, leaving the inventory untouched. */
    public List<Collectible> sortedBy(Comparator<Collectible> comparator) {
        List<Collectible> copy = new ArrayList<>(items);
        copy.sort(comparator);
        return Collections.unmodifiableList(copy);
    }

    // ------------------------------------------------------------------
    // Comparators, kept here so that "oldest" means the same thing
    // wherever it is asked for.
    // ------------------------------------------------------------------

    private static Comparator<Collectible> byLowEstimateThenId() {
        return Comparator
                .comparingInt((Collectible item) -> item.getYearEstimate().getLowEstimate())
                .thenComparing(Collectible::getId);
    }

    private static Comparator<Collectible> byMiddleEstimateThenId() {
        return Comparator
                .comparingInt((Collectible item) -> item.getYearEstimate().getMiddleEstimate())
                .thenComparing(Collectible::getId);
    }

    private static Comparator<Collectible> byPriceThenId() {
        return Comparator
                .comparing(Collectible::getStartingPrice)
                .thenComparing(Collectible::getId);
    }
}
