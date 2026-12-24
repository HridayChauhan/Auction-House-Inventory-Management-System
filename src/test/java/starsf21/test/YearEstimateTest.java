package starsf21.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import starsf21.model.YearEstimate;

/**
 * Unit tests for the year estimate.
 *
 * <p>The middle estimate is the figure the auction house publishes, so the
 * rounding rules are tested at both ends: an odd sum, an even sum, and the
 * degenerate case where both estimates are the same year. The boundary tests
 * exist because the sum of the two years is computed before it is halved, and
 * two large years can overflow an {@code int}.</p>
 */
class YearEstimateTest {

    @Test
    @DisplayName("middle estimate of an even sum is exact")
    void middleOfEvenSum() {
        YearEstimate years = new YearEstimate(1620, 1640);
        assertEquals(1630, years.getMiddleEstimate());
    }

    @Test
    @DisplayName("middle estimate of an odd sum is rounded to a whole year")
    void middleOfOddSum() {
        YearEstimate years = new YearEstimate(1620, 1641);
        assertEquals(1631, years.getMiddleEstimate());
    }

    @Test
    @DisplayName("middle estimate of a half year rounds up, never down")
    void middleOfHalfYear() {
        YearEstimate years = new YearEstimate(1900, 1901);
        assertEquals(1901, years.getMiddleEstimate());
    }

    @Test
    @DisplayName("identical estimates give a middle estimate equal to both")
    void middleOfIdenticalYears() {
        YearEstimate years = new YearEstimate(1975, 1975);
        assertEquals(1975, years.getMiddleEstimate());
        assertEquals(0, years.getSpread());
    }

    @Test
    @DisplayName("spread is the distance between the two estimates")
    void spread() {
        assertEquals(45, new YearEstimate(1855, 1900).getSpread());
        assertEquals(0, new YearEstimate(1900, 1900).getSpread());
    }

    @Test
    @DisplayName("a low estimate above the high estimate is rejected")
    void lowAboveHighIsRejected() {
        IllegalArgumentException problem =
                assertThrows(IllegalArgumentException.class, () -> new YearEstimate(1790, 1750));
        assertEquals("low year estimate 1790 is greater than high year estimate 1750",
                problem.getMessage());
    }

    @Test
    @DisplayName("a negative year is rejected")
    void negativeYearIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new YearEstimate(-1, 1900));
    }

    @Test
    @DisplayName("two large years do not overflow the middle estimate")
    void middleEstimateDoesNotOverflow() {
        YearEstimate years = new YearEstimate(1_500_000_000, 1_500_000_000);
        assertEquals(1_500_000_000, years.getMiddleEstimate());
    }

    @Test
    @DisplayName("the middle estimate is correct at the largest possible year")
    void middleEstimateAtIntegerMax() {
        YearEstimate years = new YearEstimate(Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, years.getMiddleEstimate());
    }

    @Test
    @DisplayName("rounding still works for a large odd sum")
    void middleEstimateOfLargeOddSum() {
        YearEstimate years = new YearEstimate(1_000_000_000, 1_000_000_001);
        assertEquals(1_000_000_001, years.getMiddleEstimate());
    }
}
