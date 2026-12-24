package starsf21.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * A toy: a figurine, a die-cast car, a collectable card and so on.
 *
 * <p>Beyond the kind of toy and its name, the client needs to know whether it
 * belongs to a wider collection, because a toy that completes a set is worth
 * more than the same toy on its own. The collection name is therefore allowed
 * to be empty: an empty value means the toy stands alone.</p>
 */
public final class Toy extends Collectible {

    /** Used when the toy is not part of any collection. */
    public static final String NO_COLLECTION = "";

    private final String toyType;
    private final String name;
    private final String collection;

    public Toy(String id,
               String owner,
               Condition condition,
               BigDecimal startingPrice,
               YearEstimate yearEstimate,
               String toyType,
               String name,
               String collection) {
        super(id, owner, condition, startingPrice, yearEstimate);
        this.toyType = require(toyType, "toy type");
        this.name = require(name, "name");
        this.collection = collection == null ? NO_COLLECTION : collection.trim();
    }

    private static String require(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    public String getToyType() {
        return toyType;
    }

    public String getName() {
        return name;
    }

    public String getCollection() {
        return collection;
    }

    public boolean isPartOfCollection() {
        return !collection.isEmpty();
    }

    @Override
    public String getTypeCode() {
        return "toy";
    }

    @Override
    public String getTypeLabel() {
        return "Toy";
    }

    @Override
    public String getShortDescriptor() {
        return name + " (" + toyType + (isPartOfCollection() ? ", " + collection : "") + ")";
    }

    @Override
    public List<String> getExtraFieldLabels() {
        return List.of("Toy type", "Name", "Collection");
    }

    @Override
    public List<String> getExtraFieldValues() {
        return List.of(toyType, name, isPartOfCollection() ? collection : "not part of a collection");
    }

    @Override
    public List<String> getExtraFieldStorageValues() {
        return List.of(toyType, name, collection);
    }
}
