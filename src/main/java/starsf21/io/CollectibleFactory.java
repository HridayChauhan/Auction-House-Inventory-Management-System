package starsf21.io;

import java.math.BigDecimal;
import starsf21.model.Collectible;
import starsf21.model.Condition;
import starsf21.model.Memorabilia;
import starsf21.model.Sculpture;
import starsf21.model.Toy;
import starsf21.model.VinylRecord;
import starsf21.model.YearEstimate;

/**
 * Builds a {@link Collectible} from the fields of one record.
 *
 * <p>Since stage 3 a data file mixes several kinds of object, and the first
 * field of every record says which kind it is. This class is the only place
 * that knows that mapping, so adding a fifth type later means adding one
 * branch here and one subclass, and nothing else in the program changes.</p>
 *
 * <p>Column layout. Every record starts with the same seven fields, then
 * continues with the fields that belong to its own type:</p>
 *
 * <pre>
 * 0 type | 1 id | 2 owner | 3 condition | 4 starting price | 5 low year | 6 high year
 *
 * memorabilia : 7 personality name | 8 occupation | 9 object type | 10 autographed
 * vinyl       : 7 album name       | 8 artist     | 9 genre       | 10 diameter in inches
 * toy         : 7 toy type         | 8 name       | 9 collection
 * sculpture   : 7 subject          | 8 material   | 9 height in cm
 * </pre>
 */
public final class CollectibleFactory {

    /** Number of fields shared by every record. */
    private static final int COMMON_FIELDS = 7;

    private CollectibleFactory() {
        // utility class
    }

    /**
     * @param fields the record, already split on commas and trimmed
     * @return a fully built collectible
     * @throws RecordFormatException if the type is unknown or any field is wrong
     */
    public static Collectible create(String[] fields) throws RecordFormatException {
        if (fields == null || fields.length == 0) {
            throw new RecordFormatException("the record is empty");
        }
        try {
            return dispatch(fields);
        } catch (IllegalArgumentException e) {
            // The model rejected a value that was the right type but outside
            // its allowed range, for example a record diameter of 13 inches.
            throw new RecordFormatException(e.getMessage());
        }
    }

    private static Collectible dispatch(String[] fields) throws RecordFormatException {
        String typeCode = fields[0].trim().toLowerCase();
        switch (typeCode) {
            case "memorabilia":
                return readMemorabilia(fields);
            case "vinyl":
                return readVinyl(fields);
            case "toy":
                return readToy(fields);
            case "sculpture":
                return readSculpture(fields);
            case "":
                throw new RecordFormatException("the record does not start with a type");
            default:
                throw new RecordFormatException("unknown collectible type \"" + fields[0].trim()
                        + "\" (expected memorabilia, vinyl, toy or sculpture)");
        }
    }

    private static Memorabilia readMemorabilia(String[] fields) throws RecordFormatException {
        requireFieldCount(fields, COMMON_FIELDS + 4, "memorabilia");
        return new Memorabilia(
                id(fields), owner(fields), condition(fields), price(fields), years(fields),
                FieldParsers.text(fields[7], "personality name"),
                FieldParsers.text(fields[8], "personality occupation"),
                FieldParsers.text(fields[9], "object type"),
                FieldParsers.flag(fields[10], "autographed"));
    }

    private static VinylRecord readVinyl(String[] fields) throws RecordFormatException {
        requireFieldCount(fields, COMMON_FIELDS + 4, "vinyl");
        return new VinylRecord(
                id(fields), owner(fields), condition(fields), price(fields), years(fields),
                FieldParsers.text(fields[7], "album name"),
                FieldParsers.text(fields[8], "artist"),
                FieldParsers.text(fields[9], "genre"),
                FieldParsers.integer(fields[10], "diameter"));
    }

    private static Toy readToy(String[] fields) throws RecordFormatException {
        requireFieldCount(fields, COMMON_FIELDS + 3, "toy");
        return new Toy(
                id(fields), owner(fields), condition(fields), price(fields), years(fields),
                FieldParsers.text(fields[7], "toy type"),
                FieldParsers.text(fields[8], "name"),
                FieldParsers.optionalText(fields[9]));
    }

    private static Sculpture readSculpture(String[] fields) throws RecordFormatException {
        requireFieldCount(fields, COMMON_FIELDS + 3, "sculpture");
        return new Sculpture(
                id(fields), owner(fields), condition(fields), price(fields), years(fields),
                FieldParsers.text(fields[7], "subject"),
                FieldParsers.text(fields[8], "material"),
                FieldParsers.decimal(fields[9], "height"));
    }

    // ------------------------------------------------------------------
    // The common fields, read in one place so the four types cannot
    // drift apart.
    // ------------------------------------------------------------------

    private static void requireFieldCount(String[] fields, int expected, String type)
            throws RecordFormatException {
        if (fields.length != expected) {
            throw new RecordFormatException("a " + type + " record needs " + expected
                    + " fields but found " + fields.length
                    + (fields.length < expected ? " (fields are missing)" : " (there are too many)"));
        }
    }

    private static String id(String[] fields) throws RecordFormatException {
        return FieldParsers.text(fields[1], "id");
    }

    private static String owner(String[] fields) throws RecordFormatException {
        return FieldParsers.text(fields[2], "owner");
    }

    private static Condition condition(String[] fields) throws RecordFormatException {
        return FieldParsers.condition(fields[3], "condition");
    }

    private static BigDecimal price(String[] fields) throws RecordFormatException {
        return FieldParsers.money(fields[4], "starting price");
    }

    private static YearEstimate years(String[] fields) throws RecordFormatException {
        int low = FieldParsers.integer(fields[5], "low year estimate");
        int high = FieldParsers.integer(fields[6], "high year estimate");
        try {
            return new YearEstimate(low, high);
        } catch (IllegalArgumentException e) {
            throw new RecordFormatException(e.getMessage());
        }
    }
}
