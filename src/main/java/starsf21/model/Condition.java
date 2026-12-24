package starsf21.model;

/**
 * The condition of a collectible, as defined by the client: an item is either in
 * mint condition, has been restored, or still needs restoring.
 *
 * <p>This is a closed set of values, so it is modelled as an enumeration rather
 * than a string. The data file must use the constant names exactly
 * (MINT, RESTORED, NEEDS_RESTORING); any other value is reported as a data
 * error instead of being guessed at.</p>
 */
public enum Condition {

    MINT("Mint condition"),
    RESTORED("Restored"),
    NEEDS_RESTORING("Needs restoring");

    private final String label;

    Condition(String label) {
        this.label = label;
    }

    /** A human readable form, used by the interface and the statistics file. */
    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
