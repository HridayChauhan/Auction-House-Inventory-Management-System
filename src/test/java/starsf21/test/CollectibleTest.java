package starsf21.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Memorabilia;
import starsf21.model.Sculpture;
import starsf21.model.VinylRecord;
import starsf21.model.YearEstimate;

/**
 * Tests for the guarantees the model makes: an item that exists is a valid
 * item, and the only two facts that can change are the price and the
 * condition.
 */
class CollectibleTest {

    private static final YearEstimate YEARS = new YearEstimate(1955, 1965);

    @Test
    @DisplayName("a blank identifier is rejected")
    void blankIdentifierIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Memorabilia(
                "  ", "Hetal Modi", Condition.MINT, new BigDecimal("10"), YEARS,
                "Kiran M. Patel", "cricketer", "cricket bat", true));
    }

    @Test
    @DisplayName("a negative starting price is rejected")
    void negativePriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Memorabilia(
                "MEM-001", "Hetal Modi", Condition.MINT, new BigDecimal("-1"), YEARS,
                "Kiran M. Patel", "cricketer", "cricket bat", true));
    }

    @Test
    @DisplayName("a record diameter outside 7, 10 and 12 inches is rejected")
    void invalidDiameterIsRejected() {
        IllegalArgumentException problem = assertThrows(IllegalArgumentException.class,
                () -> new VinylRecord("VNL-001", "Pooja Solanki", Condition.MINT,
                        new BigDecimal("10"), YEARS, "Paper Boats", "Solanki Sisters",
                        "folk", 13));
        assertEquals("diameter must be 7, 10 or 12 inches but was 13", problem.getMessage());
    }

    @Test
    @DisplayName("a sculpture of no height is rejected")
    void zeroHeightIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Sculpture(
                "SCU-001", "Ketan Vyas", Condition.MINT, new BigDecimal("10"), YEARS,
                "dancing girl", "marble", 0));
    }

    @Test
    @DisplayName("the price and the condition can be changed")
    void priceAndConditionAreEditable() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        item.setStartingPrice(new BigDecimal("21000.50"));
        item.setCondition(Condition.NEEDS_RESTORING);
        assertEquals(new BigDecimal("21000.50"), item.getStartingPrice());
        assertEquals(Condition.NEEDS_RESTORING, item.getCondition());
    }

    @Test
    @DisplayName("a price can never be set to a negative amount")
    void negativePriceCannotBeSet() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        assertThrows(IllegalArgumentException.class,
                () -> item.setStartingPrice(new BigDecimal("-5")));
    }

    @Test
    @DisplayName("two items are equal when their identifiers match")
    void identityIsTheIdentifier() {
        Collectible first = Fixtures.memorabilia("MEM-001", 1955, 1965);
        Collectible second = Fixtures.sculpture("MEM-001", 1800, 1850);
        assertEquals(first, second);
    }

    @Test
    @DisplayName("the short descriptor identifies the item without the full record")
    void shortDescriptorIsShort() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        assertTrue(item.getShortDescriptor().length() < 60);
        assertTrue(item.getShortDescriptor().contains("Kiran M. Patel"));
    }

    @Test
    @DisplayName("the price is shown with the currency symbol and two decimals")
    void priceFormatting() {
        Collectible item = new Memorabilia("MEM-001", "Hetal Modi", Condition.MINT,
                new BigDecimal("18500"), YEARS, "Kiran M. Patel", "cricketer",
                "cricket bat", true);
        assertEquals("\u00A318,500.00", item.formatStartingPrice());
    }

    @Test
    @DisplayName("the full detail view lists every field of the item")
    void fullDetailsIncludeTypeSpecificFields() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        String details = item.getFullDetails();
        assertTrue(details.contains("MEM-001"));
        assertTrue(details.contains("Autographed"));
        assertTrue(details.contains("spread 10 years"));
    }
}
