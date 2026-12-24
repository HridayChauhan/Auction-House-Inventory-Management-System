package starsf21.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Locale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsf21.model.Collectible;
import starsf21.model.Condition;

/**
 * Tests for the two things the client is allowed to change, and for the way
 * money is printed.
 *
 * <p>The rule that matters here is that a price and a condition are applied
 * together or not at all. The model enforces it, which means the rule can be
 * tested without opening a dialog.</p>
 */
class CollectibleEditTest {

    @Test
    @DisplayName("a valid price and condition are both applied")
    void updateAppliesBothFields() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        item.updatePriceAndCondition(new BigDecimal("21000.50"), Condition.NEEDS_RESTORING);
        assertEquals(new BigDecimal("21000.50"), item.getStartingPrice());
        assertEquals(Condition.NEEDS_RESTORING, item.getCondition());
    }

    @Test
    @DisplayName("a null condition leaves the price untouched")
    void nullConditionLeavesPriceUnchanged() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        BigDecimal original = item.getStartingPrice();
        assertThrows(IllegalArgumentException.class,
                () -> item.updatePriceAndCondition(new BigDecimal("999.00"), null));
        assertEquals(0, original.compareTo(item.getStartingPrice()));
        assertEquals(Condition.MINT, item.getCondition());
    }

    @Test
    @DisplayName("a negative price leaves the condition untouched")
    void negativePriceLeavesConditionUnchanged() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        assertThrows(IllegalArgumentException.class,
                () -> item.updatePriceAndCondition(new BigDecimal("-5"), Condition.RESTORED));
        assertEquals(Condition.MINT, item.getCondition());
    }

    @Test
    @DisplayName("a null price leaves both fields untouched")
    void nullPriceLeavesEverythingUnchanged() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        BigDecimal original = item.getStartingPrice();
        assertThrows(IllegalArgumentException.class,
                () -> item.updatePriceAndCondition(null, Condition.RESTORED));
        assertEquals(0, original.compareTo(item.getStartingPrice()));
        assertEquals(Condition.MINT, item.getCondition());
    }

    @Test
    @DisplayName("the individual setters still work on their own")
    void individualSettersStillWork() {
        Collectible item = Fixtures.memorabilia("MEM-001", 1955, 1965);
        item.setStartingPrice(new BigDecimal("120.00"));
        item.setCondition(Condition.RESTORED);
        assertEquals(new BigDecimal("120.00"), item.getStartingPrice());
        assertEquals(Condition.RESTORED, item.getCondition());
    }

    @Test
    @DisplayName("money is formatted the same way whatever the machine locale is")
    void moneyFormattingIgnoresLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            Collectible item = Fixtures.memorabilia("MEM-001", "Hetal Modi", "18500",
                    1955, 1965, Condition.MINT);
            assertEquals("\u00A318,500.00", item.formatStartingPrice());
            assertEquals("\u00A31,234.50", Collectible.formatMoney(new BigDecimal("1234.50")));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    @DisplayName("money is shown with the currency symbol and two decimals")
    void moneyFormatting() {
        assertEquals("\u00A345,000.00", Collectible.formatMoney(new BigDecimal("45000")));
        assertEquals("\u00A3300.00", Collectible.formatMoney(new BigDecimal("300.00")));
    }
}
