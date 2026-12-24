package starsf21.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsf21.model.Collectible;
import starsf21.model.Inventory;

/**
 * The test plan for the statistic the client is most concerned about: the three
 * items whose low and high year estimates are furthest apart.
 *
 * <p>Because this figure now feeds a legally reviewed audit, the plan covers
 * the edges as well as the happy path: an empty inventory, an inventory smaller
 * than three, exactly three, more than three, equal spreads, and the guarantee
 * that asking for the ranking does not disturb the inventory itself.</p>
 */
class TopYearSpreadTest {

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = new Inventory();
    }

    private List<String> idsOf(List<Collectible> items) {
        return items.stream().map(Collectible::getId).toList();
    }

    @Test
    @DisplayName("an empty inventory produces an empty ranking")
    void emptyInventory() {
        assertTrue(inventory.getTopYearSpread(3).isEmpty());
    }

    @Test
    @DisplayName("one item produces a ranking of one")
    void oneItem() {
        inventory.addItem(Fixtures.withYears("SCU-001", 1620, 1640));
        assertEquals(List.of("SCU-001"), idsOf(inventory.getTopYearSpread(3)));
    }

    @Test
    @DisplayName("two items produce a ranking of two, widest first")
    void twoItems() {
        inventory.addItem(Fixtures.withYears("SCU-001", 1620, 1630));
        inventory.addItem(Fixtures.withYears("SCU-002", 1700, 1800));
        assertEquals(List.of("SCU-002", "SCU-001"), idsOf(inventory.getTopYearSpread(3)));
    }

    @Test
    @DisplayName("exactly three items are all returned, widest first")
    void exactlyThreeItems() {
        inventory.addItem(Fixtures.withYears("A-1", 1900, 1905));
        inventory.addItem(Fixtures.withYears("A-2", 1900, 1950));
        inventory.addItem(Fixtures.withYears("A-3", 1900, 1920));
        assertEquals(List.of("A-2", "A-3", "A-1"), idsOf(inventory.getTopYearSpread(3)));
    }

    @Test
    @DisplayName("more than three items: only the three widest are returned")
    void moreThanThreeItems() {
        inventory.addItem(Fixtures.withYears("A-1", 1900, 1905));
        inventory.addItem(Fixtures.withYears("A-2", 1900, 1950));
        inventory.addItem(Fixtures.withYears("A-3", 1900, 1920));
        inventory.addItem(Fixtures.withYears("A-4", 1900, 1945));
        inventory.addItem(Fixtures.withYears("A-5", 1900, 1901));
        assertEquals(List.of("A-2", "A-4", "A-3"), idsOf(inventory.getTopYearSpread(3)));
    }

    @Test
    @DisplayName("equal spreads are ordered by identifier, so the ranking is stable")
    void equalSpreadsAreStable() {
        inventory.addItem(Fixtures.withYears("SCU-004", 1750, 1790));
        inventory.addItem(Fixtures.withYears("MEM-004", 1920, 1960));
        inventory.addItem(Fixtures.withYears("MEM-003", 1935, 1975));
        assertEquals(List.of("MEM-003", "MEM-004", "SCU-004"),
                idsOf(inventory.getTopYearSpread(3)));
    }

    @Test
    @DisplayName("when every spread is zero the first three by identifier are returned")
    void allSpreadsZero() {
        inventory.addItem(Fixtures.withYears("C-3", 1950, 1950));
        inventory.addItem(Fixtures.withYears("C-1", 1950, 1950));
        inventory.addItem(Fixtures.withYears("C-2", 1950, 1950));
        inventory.addItem(Fixtures.withYears("C-4", 1950, 1950));
        assertEquals(List.of("C-1", "C-2", "C-3"), idsOf(inventory.getTopYearSpread(3)));
    }

    @Test
    @DisplayName("asking for zero or fewer items returns an empty ranking")
    void nonPositiveRequest() {
        inventory.addItem(Fixtures.withYears("A-1", 1900, 1990));
        assertTrue(inventory.getTopYearSpread(0).isEmpty());
        assertTrue(inventory.getTopYearSpread(-2).isEmpty());
    }

    @Test
    @DisplayName("asking for more items than exist returns what there is")
    void askingForMoreThanExist() {
        inventory.addItem(Fixtures.withYears("A-1", 1900, 1990));
        inventory.addItem(Fixtures.withYears("A-2", 1900, 1910));
        assertEquals(2, inventory.getTopYearSpread(10).size());
    }

    @Test
    @DisplayName("the ranking cannot be modified by the caller")
    void rankingIsReadOnly() {
        inventory.addItem(Fixtures.withYears("A-1", 1900, 1990));
        List<Collectible> ranking = inventory.getTopYearSpread(3);
        assertThrows(UnsupportedOperationException.class,
                () -> ranking.add(Fixtures.withYears("A-9", 1900, 1999)));
    }

    @Test
    @DisplayName("the inventory keeps its own order after a ranking is taken")
    void inventoryOrderIsUntouched() {
        inventory.addItem(Fixtures.withYears("A-1", 1900, 1905));
        inventory.addItem(Fixtures.withYears("A-2", 1900, 1990));
        inventory.addItem(Fixtures.withYears("A-3", 1900, 1950));
        inventory.getTopYearSpread(3);
        assertEquals(List.of("A-1", "A-2", "A-3"), idsOf(inventory.getItems()));
    }

    @Test
    @DisplayName("the spread used is high minus low, not the middle estimate")
    void spreadUsesBothEstimates() {
        // same middle estimate (1850), very different spreads
        inventory.addItem(Fixtures.withYears("NARROW", 1840, 1860));
        inventory.addItem(Fixtures.withYears("WIDE", 1750, 1950));
        assertEquals(List.of("WIDE", "NARROW"), idsOf(inventory.getTopYearSpread(2)));
    }

    @Test
    @DisplayName("asking for exactly as many items as have a spread returns all of them")
    void requestMatchesNumberOfSpreadItems() {
        inventory.addItem(Fixtures.withYears("A-1", 1900, 1900));
        inventory.addItem(Fixtures.withYears("A-2", 1900, 1910));
        inventory.addItem(Fixtures.withYears("A-3", 1900, 1930));
        assertEquals(2, inventory.getTopYearSpread(2).size());
        assertEquals(List.of("A-3", "A-2"), idsOf(inventory.getTopYearSpread(2)));
    }

    @Test
    @DisplayName("a large inventory still ranks the three widest correctly")
    void largeInventoryIsRankedCorrectly() {
        for (int i = 0; i < 1000; i++) {
            inventory.addItem(Fixtures.withYears("BULK-" + String.format("%04d", i),
                    1900, 1900 + (i % 50)));
        }
        inventory.addItem(Fixtures.withYears("WIDEST", 1500, 2000));
        assertEquals("WIDEST", inventory.getTopYearSpread(3).get(0).getId());
        assertEquals(3, inventory.getTopYearSpread(3).size());
    }
}
