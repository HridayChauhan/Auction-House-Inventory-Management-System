package starsf21.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * A vinyl record: an album, by an artist, in a musical genre, pressed at one of
 * three standard diameters (7, 10 or 12 inches).
 *
 * <p>The diameter is a closed set, so it is validated rather than stored as
 * free text: an LP is 12 inches, a 10 inch record is an early LP or a 78-era
 * disc, and 7 inches is a single. A record of any other size is not something
 * the auction house deals in, so the constructor rejects it and the data file
 * is flagged instead of being silently accepted.</p>
 */
public final class VinylRecord extends Collectible {

    private final String albumName;
    private final String artist;
    private final String genre;
    private final int diameterInches;

    public VinylRecord(String id,
                       String owner,
                       Condition condition,
                       BigDecimal startingPrice,
                       YearEstimate yearEstimate,
                       String albumName,
                       String artist,
                       String genre,
                       int diameterInches) {
        super(id, owner, condition, startingPrice, yearEstimate);
        this.albumName = require(albumName, "album name");
        this.artist = require(artist, "artist");
        this.genre = require(genre, "genre");
        if (diameterInches != 7 && diameterInches != 10 && diameterInches != 12) {
            throw new IllegalArgumentException(
                    "diameter must be 7, 10 or 12 inches but was " + diameterInches);
        }
        this.diameterInches = diameterInches;
    }

    private static String require(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    public String getAlbumName() {
        return albumName;
    }

    public String getArtist() {
        return artist;
    }

    public String getGenre() {
        return genre;
    }

    public int getDiameterInches() {
        return diameterInches;
    }

    @Override
    public String getTypeCode() {
        return "vinyl";
    }

    @Override
    public String getTypeLabel() {
        return "Vinyl record";
    }

    @Override
    public String getShortDescriptor() {
        return albumName + " - " + artist + " (" + diameterInches + " inch " + genre + ")";
    }

    @Override
    public List<String> getExtraFieldLabels() {
        return List.of("Album", "Artist", "Genre", "Diameter");
    }

    @Override
    public List<String> getExtraFieldValues() {
        return List.of(albumName, artist, genre, diameterInches + " inches");
    }

    @Override
    public List<String> getExtraFieldStorageValues() {
        return List.of(albumName, artist, genre, String.valueOf(diameterInches));
    }
}
