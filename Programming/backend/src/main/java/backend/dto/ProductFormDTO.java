package backend.dto;

/*
 * Design Pattern (Builder - GoF Creational, fluent variant without a Director):
 *   - Role: Product. Immutable 35-field request/response record constructed by ProductFormDTOBuilder
 *     (or deserialized by Jackson from the HTTP JSON body).
 *   - Purpose: Keeps the HTTP data contract free of validation rules, entity instantiation and
 *     per-type instanceof branches.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Holds only the flat form payload; validation and entity conversion live in
 *     ProductFormMapper and its IProductTypeFormStrategy implementations.
 *   - OCP: Conforms. No longer branches on product types in fromEntity() or toEntity().
 */
/*
 * Coupling:
 *   - ProductFormDTOBuilder: Data coupling through builder().
 *   - No dependency on Product entities, enums or exceptions.
 * Cohesion: Functional. Pure data carrier for the Add and Edit product forms (UC11-UC12).
 */

/**
 * Body of the add and edit product forms (Lab 06, ProductFormRequest). One flat record for the
 * product types; only the fields of the chosen type are populated. Dates are yyyy-MM-dd.
 * Lists are plain text: authors separated by commas, one track per line as "Title | m:ss",
 * one newspaper section per line.
 */
public record ProductFormDTO(
        String type, String title, String category, String description, String imageUrl, String barcode,
        Double height, Double width, Double length, Double weight,
        Integer originalValue, Integer currentPrice, Integer qtyStock, String stockChangeReason,
        // Book (publisher, publicationDate and language are shared with Newspaper)
        String authors, String coverType, String publisher, String publicationDate, Integer numberOfPages,
        String language, String genre,
        // Newspaper
        String editorInChief, Integer issueNumber, String publicationFrequency, String issn, String sections,
        // CD (genre and releaseDate are shared with DVD)
        String artists, String recordLabel, String tracks, String releaseDate,
        // DVD
        String discType, String director, Integer runtime, String studio, String subtitles) {

    /** Starts a fluent builder whose unset fields default to null. */
    public static ProductFormDTOBuilder builder() {
        return new ProductFormDTOBuilder();
    }
}
