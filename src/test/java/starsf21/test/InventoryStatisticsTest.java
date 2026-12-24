package starsf21.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Inventory;

/**
 * Tests for the statistics the summary file reports: the oldest and newest
 * items by both the outer estimates and the middle estimate, the price
 * extremes, the average and standard deviation, the condition breakdown, and
 * the owner list.
 */
class InventoryStatisticsTest {

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = new Inventory();
    }

    // ------------------------------------------------------------------
    // Extremes by the low and high estimates
    // ------------------------------------------------------------------

    @Test
    @DisplayName("the oldest item is chosen on the low estimate, not the middle one")
    void oldestUsesLowEstimate() {
        // The middle estimate of EARLY is 1845, which is later than LATE's 1775.
        // Only the low estimate makes EARLY the oldest.
        inventory.addItem(Fixtures.withYears("EARLY", 1700, 1990));
        inventory.addItem(Fixtures.withYears("LATE", 1750, 1800));
        assertEquals("EARLY", inventory.getOldest().map(Collectible::getId).orElseThrow());
    }

    @Test
    @DisplayName("the newest item is chosen on the high estimate, not the middle one")
    void newestUsesHighEstimate() {
        inventory.addItem(Fixtures.withYears("LATE", 1900, 1990));
        inventory.addItem(Fixtures.withYears("EARLY", 1700, 1800));
        assertEquals("LATE", inventory.getNewest().map(Collectible::getId).orElseThrow());
    }

    @Test
    @DisplayName("an empty inventory has no oldest, newest, cheapest or dearest item")
    void emptyInventoryHasNoExtremes() {
        assertEquals(Optional.empty(), inventory.getOldest());
        assertEquals(Optional.empty(), inventory.getNewest());
        assertEquals(Optional.empty(), inventory.getMostExpensive());
        assertEquals(Optional.empty(), inventory.getLeastExpensive());
    }

    // ------------------------------------------------------------------
    // Extremes by the middle estimate
    // ------------------------------------------------------------------

    @Test
    @DisplayName("the oldest item by middle estimate is the one with the lowest middle year")
    void oldestByMiddleEstimate() {
        inventory.addItem(Fixtures.withYears("WIDE", 1600, 2000));      // middle 1800
        inventory.addItem(Fixtures.withYears("NARROW", 1700, 1710));    // middle 1705
        inventory.addItem(Fixtures.withYears("RECENT", 1900, 1990));    // middle 1945
        assertEquals("NARROW",
                inventory.getOldestByMiddleEstimate().map(Collectible::getId).orElseThrow());
    }

    @Test
    @DisplayName("the newest item by middle estimate is the one with the highest middle year")
    void newestByMiddleEstimate() {
        inventory.addItem(Fixtures.withYears("WIDE", 1600, 2000));      // middle 1800
        inventory.addItem(Fixtures.withYears("NARROW", 1700, 1710));    // middle 1705
        inventory.addItem(Fixtures.withYears("RECENT", 1900, 1990));    // middle 1945
        assertEquals("RECENT",
                inventory.getNewestByMiddleEstimate().map(Collectible::getId).orElseThrow());
    }

    @Test
    @DisplayName("an empty inventory has no middle estimate extremes either")
    void emptyInventoryHasNoMiddleExtremes() {
        assertEquals(Optional.empty(), inventory.getOldestByMiddleEstimate());
        assertEquals(Optional.empty(), inventory.getNewestByMiddleEstimate());
    }

    @Test
    @DisplayName("a single item is both the oldest and the newest by middle estimate")
    void singleItemIsBothMiddleExtremes() {
        inventory.addItem(Fixtures.withYears("ONLY", 1620, 1640));
        assertEquals("ONLY",
                inventory.getOldestByMiddleEstimate().map(Collectible::getId).orElseThrow());
        assertEquals("ONLY",
                inventory.getNewestByMiddleEstimate().map(Collectible::getId).orElseThrow());
    }

    @Test
    @DisplayName("a tie on the middle estimate is broken by identifier")
    void middleEstimateTieIsBrokenByIdentifier() {
        inventory.addItem(Fixtures.withYears("Z-2", 1940, 1960));   // middle 1950
        inventory.addItem(Fixtures.withYears("A-1", 1930, 1970));   // middle 1950
        assertEquals("A-1",
                inventory.getOldestByMiddleEstimate().map(Collectible::getId).orElseThrow());
        assertEquals("A-1",
                inventory.getNewestByMiddleEstimate().map(Collectible::getId).orElseThrow());
    }

    @Test
    @DisplayName("the middle extremes are independent of the low and high extremes")
    void middleExtremesAreIndependent() {
        inventory.addItem(Fixtures.withYears("WIDEST-RANGE", 1600, 2000)); // low 1600, high 2000
        inventory.addItem(Fixtures.withYears("LOWEST-MIDDLE", 1700, 1710));
        inventory.addItem(Fixtures.withYears("HIGHEST-MIDDLE", 1900, 1990));

        assertEquals("WIDEST-RANGE", inventory.getOldest().map(Collectible::getId).orElseThrow());
        assertEquals("WIDEST-RANGE", inventory.getNewest().map(Collectible::getId).orElseThrow());
        assertEquals("LOWEST-MIDDLE",
                inventory.getOldestByMiddleEstimate().map(Collectible::getId).orElseThrow());
        assertEquals("HIGHEST-MIDDLE",
                inventory.getNewestByMiddleEstimate().map(Collectible::getId).orElseThrow());
    }

    // ------------------------------------------------------------------
    // Prices
    // ------------------------------------------------------------------

    @Test
    @DisplayName("the most and least expensive items are found by starting price")
    void priceExtremes() {
        inventory.addItem(Fixtures.memorabilia("MEM-001", "Hetal Modi", "18500", 1955, 1965,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("MEM-002", "Jayesh Desai", "4200", 1948, 1962,
                Condition.RESTORED));
        inventory.addItem(Fixtures.memorabilia("MEM-003", "Krupa Joshi", "26000", 1968, 1972,
                Condition.MINT));
        assertEquals("MEM-003", inventory.getMostExpensive().map(Collectible::getId).orElseThrow());
        assertEquals("MEM-002", inventory.getLeastExpensive().map(Collectible::getId).orElseThrow());
    }

    @Test
    @DisplayName("the average starting price is rounded to two decimal places")
    void averagePrice() {
        inventory.addItem(Fixtures.memorabilia("A-1", "Hetal Modi", "100", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-2", "Jayesh Desai", "200", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-3", "Krupa Joshi", "301", 1950, 1960,
                Condition.MINT));
        assertEquals(new BigDecimal("200.33"), inventory.getAverageStartingPrice());
    }

    @Test
    @DisplayName("the standard deviation of 100, 200 and 300 is 81.65")
    void standardDeviation() {
        inventory.addItem(Fixtures.memorabilia("A-1", "Hetal Modi", "100", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-2", "Jayesh Desai", "200", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-3", "Krupa Joshi", "300", 1950, 1960,
                Condition.MINT));
        assertEquals(81.65, inventory.getStartingPriceStandardDeviation(), 0.01);
    }

    @Test
    @DisplayName("an inventory of identical prices has no deviation")
    void standardDeviationOfIdenticalPrices() {
        inventory.addItem(Fixtures.memorabilia("A-1", "Hetal Modi", "500", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-2", "Jayesh Desai", "500", 1950, 1960,
                Condition.MINT));
        assertEquals(0.0, inventory.getStartingPriceStandardDeviation(), 0.0001);
    }

    @Test
    @DisplayName("the condition breakdown always lists all three conditions")
    void conditionBreakdownListsEveryCondition() {
        inventory.addItem(Fixtures.memorabilia("A-1", "Hetal Modi", "100", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-2", "Jayesh Desai", "100", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-3", "Krupa Joshi", "100", 1950, 1960,
                Condition.NEEDS_RESTORING));
        Map<Condition, Integer> counts = inventory.getConditionBreakdown();
        assertEquals(3, counts.size());
        assertEquals(2, counts.get(Condition.MINT));
        assertEquals(0, counts.get(Condition.RESTORED));
        assertEquals(1, counts.get(Condition.NEEDS_RESTORING));
    }

    @Test
    @DisplayName("the owner list holds each owner once, ignoring case and spacing")
    void uniqueOwners() {
        inventory.addItem(Fixtures.memorabilia("A-1", "Hetal Modi", "100", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-2", "  hetal modi ", "100", 1950, 1960,
                Condition.MINT));
        inventory.addItem(Fixtures.memorabilia("A-3", "Krupa Joshi", "100", 1950, 1960,
                Condition.MINT));
        assertEquals(2, inventory.getUniqueOwners().size());
        assertTrue(inventory.getUniqueOwners().contains("Hetal Modi"));
    }

    @Test
    @DisplayName("sorting a copy leaves the inventory in its original order")
    void sortingDoesNotReorderTheInventory() {
        inventory.addItem(Fixtures.withYears("B", 1950, 1960));
        inventory.addItem(Fixtures.withYears("A", 1950, 1960));
        var sorted = inventory.sortedBy(java.util.Comparator.comparing(Collectible::getId));
        assertEquals("A", sorted.get(0).getId());
        assertEquals("B", inventory.getItems().get(0).getId());
    }
}
