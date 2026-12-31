package backend.entities.product;

import java.time.LocalDate;

/*
 * SOLID (Lab 12):
 *   - LSP: Conforms. It can replace Product anywhere; it only adds DVD data.
 */
/*
 * Coupling:
 *   - Product: Data coupling via inheritance. Extends Product and overrides getType().
 *   - ProductType, DiscType: Data coupling. Exchanges simple enum constants.
 * Cohesion: Communicational. All fields (discType, director, runtime, studio, language, subtitles,
 *   genre, releaseDate) and accessors operate on the same DVD entity data.
 */

/** DVD (table DVD, type = DVD). */
public class DVD extends Product {

    private DiscType discType;
    private String director;
    private int runtime;
    private String studio;
    private String language;
    private String subtitles;
    private String genre;
    private LocalDate releaseDate;

    @Override
    public ProductType getType() {
        return ProductType.DVD;
    }

    public DiscType getDiscType() { return discType; }
    public void setDiscType(DiscType discType) { this.discType = discType; }
    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public int getRuntime() { return runtime; }
    public void setRuntime(int runtime) { this.runtime = runtime; }
    public String getStudio() { return studio; }
    public void setStudio(String studio) { this.studio = studio; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getSubtitles() { return subtitles; }
    public void setSubtitles(String subtitles) { this.subtitles = subtitles; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
}
