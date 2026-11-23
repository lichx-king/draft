package backend.entities.product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** CD (table CD, type = CD). */
public class CD extends Product {

    private String artists;
    private String recordLabel;
    private String genre;
    private LocalDate releaseDate;
    private List<Track> tracks = new ArrayList<>();

    @Override
    public ProductType getType() {
        return ProductType.CD;
    }

    /** Adds a track with the next track number. */
    public void addTrack(Track track) {
        track.setTrackNo(tracks.size() + 1);
        tracks.add(track);
    }

    /** Splits artists on commas. */
    public List<String> getArtistList() {
        if (artists == null || artists.isBlank()) {
            return List.of();
        }
        return Arrays.stream(artists.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public String getArtists() { return artists; }
    public void setArtists(String artists) { this.artists = artists; }
    public String getRecordLabel() { return recordLabel; }
    public void setRecordLabel(String recordLabel) { this.recordLabel = recordLabel; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public List<Track> getTracks() { return tracks; }
    public void setTracks(List<Track> tracks) { this.tracks = tracks; }
}
