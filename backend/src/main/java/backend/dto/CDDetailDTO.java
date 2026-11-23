package backend.dto;

import java.time.LocalDate;
import java.util.List;

import backend.entities.product.CD;

/** Detail of a CD. */
public class CDDetailDTO extends ProductDetailDTO {

    private final List<String> artists;
    private final String recordLabel;
    private final String genre;
    private final LocalDate releaseDate;
    /** "title – mm:ss" ordered by trackNo. */
    private final List<String> tracks;

    public CDDetailDTO(CD cd) {
        copyCommonFields(cd);
        artists = cd.getArtistList();
        recordLabel = cd.getRecordLabel();
        genre = cd.getGenre();
        releaseDate = cd.getReleaseDate();
        tracks = cd.getTracks().stream().map(t -> t.getTitle() + " – " + t.getFormattedLength()).toList();
    }

    @Override
    protected DetailSectionDTO buildTypeSpecificSection() {
        DetailSectionDTO section = new DetailSectionDTO("CD details")
                .addRow("Artist(s)", artists)
                .addRow("Record label", recordLabel)
                .addRow("Genre", genre);
        for (int i = 0; i < tracks.size(); i++) {
            section.addRow("Track " + (i + 1), tracks.get(i));
        }
        return section.addRow("Release date", releaseDate);
    }

    public List<String> getArtists() { return artists; }
    public String getRecordLabel() { return recordLabel; }
    public String getGenre() { return genre; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public List<String> getTracks() { return tracks; }
}
