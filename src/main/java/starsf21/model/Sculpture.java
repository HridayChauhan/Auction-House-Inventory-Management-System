package starsf21.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * A sculpture: the subject it represents, the material it is made of and its
 * height.
 *
 * <p>Height is held in centimetres as a decimal, because pieces are catalogued
 * to the nearest half centimetre.</p>
 */
public final class Sculpture extends Collectible {

    private final String subject;
    private final String material;
    private final double heightCm;

    public Sculpture(String id,
                     String owner,
                     Condition condition,
                     BigDecimal startingPrice,
                     YearEstimate yearEstimate,
                     String subject,
                     String material,
                     double heightCm) {
        super(id, owner, condition, startingPrice, yearEstimate);
        this.subject = require(subject, "subject");
        this.material = require(material, "material");
        if (heightCm <= 0) {
            throw new IllegalArgumentException("height must be greater than zero but was " + heightCm);
        }
        this.heightCm = heightCm;
    }

    private static String require(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    public String getSubject() {
        return subject;
    }

    public String getMaterial() {
        return material;
    }

    public double getHeightCm() {
        return heightCm;
    }

    @Override
    public String getTypeCode() {
        return "sculpture";
    }

    @Override
    public String getTypeLabel() {
        return "Sculpture";
    }

    @Override
    public String getShortDescriptor() {
        return subject + " (" + material + ", " + trimNumber(heightCm) + " cm)";
    }

    private static String trimNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    @Override
    public List<String> getExtraFieldLabels() {
        return List.of("Subject", "Material", "Height");
    }

    @Override
    public List<String> getExtraFieldValues() {
        return List.of(subject, material, trimNumber(heightCm) + " cm");
    }

    @Override
    public List<String> getExtraFieldStorageValues() {
        return List.of(subject, material, trimNumber(heightCm));
    }
}
