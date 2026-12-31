package backend.dto;

/*
 * Design Pattern (Builder - GoF Creational, fluent variant without a Director):
 *   - Role: Builder. Builds an immutable 35-field ProductFormDTO step by step with named setters;
 *     unset optional or other-type fields stay null by default.
 *   - Purpose: Replaces 21 mutable null local variables and a fragile 35-argument positional
 *     constructor call in the original ProductFormDTO.fromEntity(). Lets ProductFormMapper populate
 *     common fields and each IProductTypeFormStrategy populate only its own type's fields.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Responsible solely for assembling a ProductFormDTO instance.
 */
/*
 * Coupling:
 *   - ProductFormDTO: Data coupling. Passes all accumulated field values to the record constructor.
 * Cohesion: Functional. Every method sets one field of the ProductFormDTO under construction.
 */

/** Fluent builder for constructing immutable {@link ProductFormDTO} instances. */
public final class ProductFormDTOBuilder {

    private String type;
    private String title;
    private String category;
    private String description;
    private String imageUrl;
    private String barcode;
    private Double height;
    private Double width;
    private Double length;
    private Double weight;
    private Integer originalValue;
    private Integer currentPrice;
    private Integer qtyStock;
    private String stockChangeReason;

    // Book & shared fields
    private String authors;
    private String coverType;
    private String publisher;
    private String publicationDate;
    private Integer numberOfPages;
    private String language;
    private String genre;

    // Newspaper fields
    private String editorInChief;
    private Integer issueNumber;
    private String publicationFrequency;
    private String issn;
    private String sections;

    // CD & shared fields
    private String artists;
    private String recordLabel;
    private String tracks;
    private String releaseDate;

    // DVD fields
    private String discType;
    private String director;
    private Integer runtime;
    private String studio;
    private String subtitles;

    public ProductFormDTOBuilder type(String type) { this.type = type; return this; }
    public ProductFormDTOBuilder title(String title) { this.title = title; return this; }
    public ProductFormDTOBuilder category(String category) { this.category = category; return this; }
    public ProductFormDTOBuilder description(String description) { this.description = description; return this; }
    public ProductFormDTOBuilder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
    public ProductFormDTOBuilder barcode(String barcode) { this.barcode = barcode; return this; }
    public ProductFormDTOBuilder height(Double height) { this.height = height; return this; }
    public ProductFormDTOBuilder width(Double width) { this.width = width; return this; }
    public ProductFormDTOBuilder length(Double length) { this.length = length; return this; }
    public ProductFormDTOBuilder weight(Double weight) { this.weight = weight; return this; }
    public ProductFormDTOBuilder originalValue(Integer originalValue) { this.originalValue = originalValue; return this; }
    public ProductFormDTOBuilder currentPrice(Integer currentPrice) { this.currentPrice = currentPrice; return this; }
    public ProductFormDTOBuilder qtyStock(Integer qtyStock) { this.qtyStock = qtyStock; return this; }
    public ProductFormDTOBuilder stockChangeReason(String stockChangeReason) { this.stockChangeReason = stockChangeReason; return this; }

    public ProductFormDTOBuilder authors(String authors) { this.authors = authors; return this; }
    public ProductFormDTOBuilder coverType(String coverType) { this.coverType = coverType; return this; }
    public ProductFormDTOBuilder publisher(String publisher) { this.publisher = publisher; return this; }
    public ProductFormDTOBuilder publicationDate(String publicationDate) { this.publicationDate = publicationDate; return this; }
    public ProductFormDTOBuilder numberOfPages(Integer numberOfPages) { this.numberOfPages = numberOfPages; return this; }
    public ProductFormDTOBuilder language(String language) { this.language = language; return this; }
    public ProductFormDTOBuilder genre(String genre) { this.genre = genre; return this; }

    public ProductFormDTOBuilder editorInChief(String editorInChief) { this.editorInChief = editorInChief; return this; }
    public ProductFormDTOBuilder issueNumber(Integer issueNumber) { this.issueNumber = issueNumber; return this; }
    public ProductFormDTOBuilder publicationFrequency(String publicationFrequency) { this.publicationFrequency = publicationFrequency; return this; }
    public ProductFormDTOBuilder issn(String issn) { this.issn = issn; return this; }
    public ProductFormDTOBuilder sections(String sections) { this.sections = sections; return this; }

    public ProductFormDTOBuilder artists(String artists) { this.artists = artists; return this; }
    public ProductFormDTOBuilder recordLabel(String recordLabel) { this.recordLabel = recordLabel; return this; }
    public ProductFormDTOBuilder tracks(String tracks) { this.tracks = tracks; return this; }
    public ProductFormDTOBuilder releaseDate(String releaseDate) { this.releaseDate = releaseDate; return this; }

    public ProductFormDTOBuilder discType(String discType) { this.discType = discType; return this; }
    public ProductFormDTOBuilder director(String director) { this.director = director; return this; }
    public ProductFormDTOBuilder runtime(Integer runtime) { this.runtime = runtime; return this; }
    public ProductFormDTOBuilder studio(String studio) { this.studio = studio; return this; }
    public ProductFormDTOBuilder subtitles(String subtitles) { this.subtitles = subtitles; return this; }

    /** Builds the immutable ProductFormDTO from the accumulated values. */
    public ProductFormDTO build() {
        return new ProductFormDTO(
                type, title, category, description, imageUrl, barcode,
                height, width, length, weight,
                originalValue, currentPrice, qtyStock, stockChangeReason,
                authors, coverType, publisher, publicationDate, numberOfPages, language, genre,
                editorInChief, issueNumber, publicationFrequency, issn, sections,
                artists, recordLabel, tracks, releaseDate,
                discType, director, runtime, studio, subtitles);
    }
}
