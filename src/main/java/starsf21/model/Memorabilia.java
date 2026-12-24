package starsf21.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Items that belonged to a famous person: a signed cricket bat, a stage
 * costume, a set of playing cards and so on.
 *
 * <p>On top of the common collectible facts, memorabilia records who the
 * object belonged to (their name and occupation), what kind of object it is,
 * and whether it carries an autograph.</p>
 *
 * <p>The object type is kept as free text rather than an enumeration: the
 * client listed "playing cards, clothes, sporting equipment, etc.", and that
 * "etc." means the set is open. An enumeration here would reject the first
 * kind of object the client had not thought of yet.</p>
 */
public final class Memorabilia extends Collectible {

    private final String personalityName;
    private final String personalityOccupation;
    private final String objectType;
    private final boolean autographed;

    public Memorabilia(String id,
                       String owner,
                       Condition condition,
                       BigDecimal startingPrice,
                       YearEstimate yearEstimate,
                       String personalityName,
                       String personalityOccupation,
                       String objectType,
                       boolean autographed) {
        super(id, owner, condition, startingPrice, yearEstimate);
        this.personalityName = require(personalityName, "personality name");
        this.personalityOccupation = require(personalityOccupation, "personality occupation");
        this.objectType = require(objectType, "object type");
        this.autographed = autographed;
    }

    private static String require(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    public String getPersonalityName() {
        return personalityName;
    }

    public String getPersonalityOccupation() {
        return personalityOccupation;
    }

    public String getObjectType() {
        return objectType;
    }

    public boolean isAutographed() {
        return autographed;
    }

    @Override
    public String getTypeCode() {
        return "memorabilia";
    }

    @Override
    public String getTypeLabel() {
        return "Memorabilia";
    }

    @Override
    public String getShortDescriptor() {
        return objectType + " of " + personalityName + (autographed ? " (autographed)" : "");
    }

    @Override
    public List<String> getExtraFieldLabels() {
        return List.of("Personality", "Occupation", "Object type", "Autographed");
    }

    @Override
    public List<String> getExtraFieldValues() {
        return List.of(personalityName,
                personalityOccupation,
                objectType,
                autographed ? "yes" : "no");
    }

    @Override
    public List<String> getExtraFieldStorageValues() {
        return List.of(personalityName,
                personalityOccupation,
                objectType,
                String.valueOf(autographed));
    }
}
