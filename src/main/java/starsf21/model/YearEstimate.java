package starsf21.model;

/**
 * The estimated year of origin of a collectible.
 *
 * <p>From stage 3 onwards the client gives two years for every item: a low
 * estimate and a high estimate. The middle (average) of the two is what the
 * auction house normally uses as "the" estimate, but the two individual years
 * are still shown to buyers, so both are kept here.</p>
 *
 * <p>The class is immutable: once an estimate has been read from the data file
 * it cannot change. The middle estimate is always a whole year, as required by
 * the stage 3 notes.</p>
 */
public final class YearEstimate {

    private final int lowEstimate;
    private final int highEstimate;

    /**
     * @param lowEstimate  the lower of the two estimated years
     * @param highEstimate the higher of the two estimated years
     * @throws IllegalArgumentException if either year is negative, or if the low
     *                                  estimate is greater than the high estimate
     */
    public YearEstimate(int lowEstimate, int highEstimate) {
        if (lowEstimate < 0 || highEstimate < 0) {
            throw new IllegalArgumentException(
                    "year estimates cannot be negative (low " + lowEstimate
                            + ", high " + highEstimate + ")");
        }
        if (lowEstimate > highEstimate) {
            throw new IllegalArgumentException(
                    "low year estimate " + lowEstimate
                            + " is greater than high year estimate " + highEstimate);
        }
        this.lowEstimate = lowEstimate;
        this.highEstimate = highEstimate;
    }

    public int getLowEstimate() {
        return lowEstimate;
    }

    public int getHighEstimate() {
        return highEstimate;
    }

    /**
     * The middle of the two estimates, rounded to a whole year.
     *
     * <p>The sum is computed as a {@code long} before dividing. Two perfectly
     * ordinary {@code int} years whose total passes {@code Integer.MAX_VALUE}
     * would otherwise wrap round to a negative number and produce a nonsense
     * middle year, which is why the cast is there even though no real
     * collectible is three billion years old.</p>
     *
     * <p>The division is done as a {@code double} and then rounded, so 1620 and
     * 1641 give 1631 rather than a truncated 1630.</p>
     */
    public int getMiddleEstimate() {
        return (int) Math.round(((long) lowEstimate + highEstimate) / 2.0);
    }

    /**
     * How far apart the two estimates are. This is the figure the stage 3
     * statistics rank items by: the larger the spread, the less certain the
     * auction house is about the item.
     */
    public int getSpread() {
        return highEstimate - lowEstimate;
    }

    @Override
    public String toString() {
        return lowEstimate + "-" + highEstimate + " (mid " + getMiddleEstimate() + ")";
    }
}
