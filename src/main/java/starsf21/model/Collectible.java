package starsf21.model;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Root of the collectible hierarchy.
 *
 * <p>Every item the auction house sells has the same five core facts: an
 * internal identifier, an owner, a condition, a starting price and an
 * estimated year of origin. Everything else depends on what kind of object it
 * is, so that part is pushed down into the subclasses
 * ({@link Memorabilia}, {@link VinylRecord}, {@link Toy}, {@link Sculpture}).</p>
 *
 * <p>The class is abstract because an item is never "just a collectible" in
 * this domain; it is always one of the concrete types. The constructor is
 * protected so that only subclasses can be created, and it validates its
 * arguments so that a {@code Collectible} that exists is always a valid
 * collectible. That single guarantee removes the need for defensive checks
 * everywhere else in the program.</p>
 *
 * <p>Only the price and the condition can change after construction, because
 * those are the two facts the client asked to be able to edit. The rest are
 * final: an item's identifier and its year estimate do not change once the
 * item has been catalogued.</p>
 */
public abstract class Collectible {

    /** Currency used by the auction house for starting prices. */
    public static final String CURRENCY_SYMBOL = "\u00A3";

    /**
     * Prices are formatted for a UK audience whatever the machine is set to.
     * Without this, a machine running a European locale prints 18.500,50 and a
     * comma appears inside a value that is later written to a CSV file.
     */
    private static final Locale PRICE_LOCALE = Locale.UK;

    private final String id;
    private final String owner;
    private final YearEstimate yearEstimate;

    private Condition condition;
    private BigDecimal startingPrice;

    /**
     * @param id            the auction house's internal identifier, e.g. MEM-001
     * @param owner         the name of the person who consigned the item
     * @param condition     mint, restored or needs restoring
     * @param startingPrice the opening price of the auction, in pounds
     * @param yearEstimate  the low and high estimated years of origin
     */
    protected Collectible(String id,
                          String owner,
                          Condition condition,
                          BigDecimal startingPrice,
                          YearEstimate yearEstimate) {
        this.id = requireText(id, "identifier");
        this.owner = requireText(owner, "owner");
        this.condition = requireCondition(condition);
        this.startingPrice = requirePrice(startingPrice);
        this.yearEstimate = Objects.requireNonNull(yearEstimate, "year estimate must not be null");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    private static BigDecimal requirePrice(BigDecimal price) {
        if (price == null) {
            throw new IllegalArgumentException("starting price must not be null");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("starting price must not be negative");
        }
        return price;
    }

    private static Condition requireCondition(Condition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("condition must not be null");
        }
        return condition;
    }

    // ------------------------------------------------------------------
    // Core properties
    // ------------------------------------------------------------------

    public final String getId() {
        return id;
    }

    public final String getOwner() {
        return owner;
    }

    public final YearEstimate getYearEstimate() {
        return yearEstimate;
    }

    public final Condition getCondition() {
        return condition;
    }

    public final BigDecimal getStartingPrice() {
        return startingPrice;
    }

    /** Changes the condition of the item; the client can do this from the interface. */
    public final void setCondition(Condition condition) {
        this.condition = requireCondition(condition);
    }

    /** Changes the starting price of the item; the client can do this from the interface. */
    public final void setStartingPrice(BigDecimal startingPrice) {
        this.startingPrice = requirePrice(startingPrice);
    }

    /**
     * Changes the price and the condition together, or changes neither.
     *
     * <p>Both values are validated before either is written, so a rejected
     * condition cannot leave a half applied price behind. The interface calls
     * this method rather than the two setters for exactly that reason.</p>
     *
     * @throws IllegalArgumentException if either value is invalid
     */
    public final void updatePriceAndCondition(BigDecimal startingPrice, Condition condition) {
        BigDecimal validatedPrice = requirePrice(startingPrice);
        Condition validatedCondition = requireCondition(condition);
        this.startingPrice = validatedPrice;
        this.condition = validatedCondition;
    }

    /** The starting price formatted for display, e.g. {@code £12,500.00}. */
    public final String formatStartingPrice() {
        return formatMoney(startingPrice);
    }

    /**
     * Formats an amount of money the same way everywhere, in the currency and
     * the number format the auction house expects, regardless of the machine
     * locale. Used by the statistics report as well as by the interface.
     */
    public static String formatMoney(BigDecimal amount) {
        DecimalFormat format = new DecimalFormat("#,##0.00",
                DecimalFormatSymbols.getInstance(PRICE_LOCALE));
        return CURRENCY_SYMBOL + format.format(amount);
    }

    // ------------------------------------------------------------------
    // What each concrete type must provide
    // ------------------------------------------------------------------

    /** The token used in the data file to identify this type, e.g. {@code vinyl}. */
    public abstract String getTypeCode();

    /** The name shown to the user, e.g. {@code Vinyl record}. */
    public abstract String getTypeLabel();

    /**
     * A short description, used wherever the full record would be too long to
     * read: the statistics file and the item list in the interface.
     */
    public abstract String getShortDescriptor();

    /** Labels of the fields that only this type has, in display order. */
    public abstract List<String> getExtraFieldLabels();

    /** Values of the fields that only this type has, in the same order as the labels. */
    public abstract List<String> getExtraFieldValues();

    /**
     * The same values, but written the way the data file stores them: no units,
     * true/false rather than yes/no, and so on. Keeping the storage form in the
     * model means the file writer never has to ask what kind of item it is
     * holding.
     */
    public abstract List<String> getExtraFieldStorageValues();

    /**
     * Everything known about the item, one fact per line, for the "More Info"
     * view.
     */
    public final String getFullDetails() {
        List<String> lines = new ArrayList<>();
        lines.add("Identifier        : " + id);
        lines.add("Type              : " + getTypeLabel());
        lines.add("Item              : " + getShortDescriptor());
        lines.add("Owner             : " + owner);
        lines.add("Condition         : " + condition.getLabel());
        lines.add("Starting price    : " + formatStartingPrice());
        lines.add("Year of origin    : " + yearEstimate.getLowEstimate()
                + " to " + yearEstimate.getHighEstimate()
                + "   (mid " + yearEstimate.getMiddleEstimate()
                + ", spread " + yearEstimate.getSpread() + " years)");

        List<String> labels = getExtraFieldLabels();
        List<String> values = getExtraFieldValues();
        for (int i = 0; i < labels.size(); i++) {
            lines.add(pad(labels.get(i)) + ": " + values.get(i));
        }
        return String.join(System.lineSeparator(), lines);
    }

    private static String pad(String label) {
        StringBuilder padded = new StringBuilder(label);
        while (padded.length() < 18) {
            padded.append(' ');
        }
        return padded.toString();
    }

    @Override
    public String toString() {
        return id + " " + getShortDescriptor();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Collectible)) {
            return false;
        }
        return id.equals(((Collectible) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
