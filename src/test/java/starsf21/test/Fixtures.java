package starsf21.test;

import java.math.BigDecimal;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Memorabilia;
import starsf21.model.Sculpture;
import starsf21.model.VinylRecord;
import starsf21.model.YearEstimate;

/**
 * Small builders shared by the tests, so that each test only states the one
 * fact it is about. Everything not mentioned in a test is deliberately
 * unremarkable: mint condition, an owner called Hetal Modi, and so on.
 */
final class Fixtures {

    private Fixtures() {
    }

    static Memorabilia memorabilia(String id, int lowYear, int highYear) {
        return new Memorabilia(id, "Hetal Modi", Condition.MINT,
                new BigDecimal("1000.00"), new YearEstimate(lowYear, highYear),
                "Kiran M. Patel", "cricketer", "cricket bat", true);
    }

    static Memorabilia memorabilia(String id, String owner, String price,
                                   int lowYear, int highYear, Condition condition) {
        return new Memorabilia(id, owner, condition, new BigDecimal(price),
                new YearEstimate(lowYear, highYear),
                "Kiran M. Patel", "cricketer", "cricket bat", false);
    }

    static Sculpture sculpture(String id, int lowYear, int highYear) {
        return new Sculpture(id, "Ketan Vyas", Condition.RESTORED,
                new BigDecimal("5000.00"), new YearEstimate(lowYear, highYear),
                "dancing girl", "marble", 68);
    }

    static VinylRecord vinyl(String id, int lowYear, int highYear) {
        return new VinylRecord(id, "Pooja Solanki", Condition.NEEDS_RESTORING,
                new BigDecimal("780.00"), new YearEstimate(lowYear, highYear),
                "Paper Boats", "Solanki Sisters", "folk", 7);
    }

    /** Just enough of an item to carry a year estimate. */
    static Collectible withYears(String id, int lowYear, int highYear) {
        return sculpture(id, lowYear, highYear);
    }
}
