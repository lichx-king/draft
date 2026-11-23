package backend.dto;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import backend.entities.product.DVD;
import backend.entities.product.DiscType;

/** Detail of a DVD. */
public class DVDDetailDTO extends ProductDetailDTO {

    private final String discType;
    private final String director;
    private final int runtime;
    private final String studio;
    private final String language;
    private final List<String> subtitles;
    private final String genre;
    private final LocalDate releaseDate;

    public DVDDetailDTO(DVD dvd) {
        copyCommonFields(dvd);
        discType = dvd.getDiscType() == DiscType.HD_DVD ? "HD-DVD" : "Blu-ray";
        director = dvd.getDirector();
        runtime = dvd.getRuntime();
        studio = dvd.getStudio();
        language = dvd.getLanguage();
        subtitles = dvd.getSubtitles() == null ? List.of()
                : Arrays.stream(dvd.getSubtitles().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        genre = dvd.getGenre();
        releaseDate = dvd.getReleaseDate();
    }

    @Override
    protected DetailSectionDTO buildTypeSpecificSection() {
        return new DetailSectionDTO("DVD details")
                .addRow("Disc type", discType)
                .addRow("Director", director)
                .addRow("Runtime", runtime + " minutes")
                .addRow("Studio", studio)
                .addRow("Language", language)
                .addRow("Subtitles", subtitles)
                .addRow("Release date", releaseDate)
                .addRow("Genre", genre);
    }

    public String getDiscType() { return discType; }
    public String getDirector() { return director; }
    public int getRuntime() { return runtime; }
    public String getStudio() { return studio; }
    public String getLanguage() { return language; }
    public List<String> getSubtitles() { return subtitles; }
    public String getGenre() { return genre; }
    public LocalDate getReleaseDate() { return releaseDate; }
}
