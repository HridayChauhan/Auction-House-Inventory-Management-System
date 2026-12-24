package starsf21.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Inventory;
import starsf21.model.Memorabilia;
import starsf21.model.YearEstimate;

/**
 * The client uses identifiers internally to label and store items, so two items
 * may not share one. These tests hold that rule in place, at the level where it
 * is enforced.
 */
class DuplicateIdentifierTest {

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = new Inventory();
    }

    @Test
    @DisplayName("adding the same identifier twice is rejected")
    void duplicateIsRejected() {
        inventory.addItem(Fixtures.memorabilia("MEM-001", 1955, 1965));
        IllegalArgumentException problem = assertThrows(IllegalArgumentException.class,
                () -> inventory.addItem(Fixtures.memorabilia("MEM-001", 1970, 1980)));
        assertTrue(problem.getMessage().contains("MEM-001"));
        assertTrue(problem.getMessage().toLowerCase().contains("duplicate"));
    }

    @Test
    @DisplayName("a rejected duplicate leaves the inventory unchanged")
    void sizeIsUnchangedAfterRejection() {
        inventory.addItem(Fixtures.memorabilia("MEM-001", 1955, 1965));
        assertThrows(IllegalArgumentException.class,
                () -> inventory.addItem(Fixtures.memorabilia("MEM-001", 1970, 1980)));
        assertEquals(1, inventory.size());
        assertEquals("Hetal Modi", inventory.getItems().get(0).getOwner());
    }

    @Test
    @DisplayName("identifiers are unique across the whole catalogue, not per type")
    void duplicateAcrossTypesIsRejected() {
        inventory.addItem(Fixtures.sculpture("SAME-001", 1620, 1640));
        assertThrows(IllegalArgumentException.class,
                () -> inventory.addItem(Fixtures.vinyl("SAME-001", 1960, 1970)));
        assertEquals(1, inventory.size());
    }

    @Test
    @DisplayName("a null item is still rejected")
    void nullItemIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> inventory.addItem(null));
    }

    @Test
    @DisplayName("the inventory can be asked whether an identifier is already used")
    void containsIdentifierReportsKnownIds() {
        inventory.addItem(Fixtures.memorabilia("MEM-001", 1955, 1965));
        assertTrue(inventory.containsIdentifier("MEM-001"));
        assertFalse(inventory.containsIdentifier("MEM-002"));
        assertFalse(inventory.containsIdentifier(null));
    }

    @Test
    @DisplayName("two items with different identifiers both load")
    void differentIdentifiersAreBothAccepted() {
        inventory.addItem(Fixtures.memorabilia("MEM-001", 1955, 1965));
        inventory.addItem(new Memorabilia("MEM-002", "Jayesh Desai", Condition.RESTORED,
                new BigDecimal("4200"), new YearEstimate(1948, 1962),
                "Vasant R. Desai", "classical vocalist", "harmonium", false));
        assertEquals(2, inventory.size());
    }
}
