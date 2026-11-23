package backend.dto;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import backend.entities.product.Book;
import backend.entities.product.BookAuthor;
import backend.entities.product.CD;
import backend.entities.product.CoverType;
import backend.entities.product.DVD;
import backend.entities.product.DiscType;
import backend.entities.product.Newspaper;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.entities.product.Section;
import backend.entities.product.Track;
import backend.exceptions.InvalidProductDataException;

/**
 * Body of the add and edit product forms (Lab 06, ProductFormRequest). One flat object for the
 * four product types; only the fields of the chosen type are read. Dates are yyyy-MM-dd.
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

    /** Fills the form with an existing product, for the edit screen. */
    public static ProductFormDTO fromEntity(Product p) {
        String authors = null, coverType = null, publisher = null, publicationDate = null, language = null,
                genre = null, editorInChief = null, publicationFrequency = null, issn = null, sections = null,
                artists = null, recordLabel = null, tracks = null, releaseDate = null, discType = null,
                director = null, studio = null, subtitles = null;
        Integer numberOfPages = null, issueNumber = null, runtime = null;
        if (p instanceof Book b) {
            authors = String.join(", ", b.getAuthors().stream().map(BookAuthor::getName).toList());
            coverType = b.getCoverType() == null ? null : b.getCoverType().name();
            publisher = b.getPublisher();
            publicationDate = text(b.getPublicationDate());
            numberOfPages = b.getNumberOfPages();
            language = b.getLanguage();
            genre = b.getGenre();
        } else if (p instanceof Newspaper n) {
            editorInChief = n.getEditorInChief();
            publisher = n.getPublisher();
            publicationDate = text(n.getPublicationDate());
            issueNumber = n.getIssueNumber();
            publicationFrequency = n.getPublicationFrequency();
            issn = n.getIssn();
            language = n.getLanguage();
            sections = String.join("\n", n.getSections().stream().map(Section::getTitle).toList());
        } else if (p instanceof CD c) {
            artists = c.getArtists();
            recordLabel = c.getRecordLabel();
            genre = c.getGenre();
            releaseDate = text(c.getReleaseDate());
            tracks = String.join("\n", c.getTracks().stream()
                    .map(t -> t.getTitle() + " | " + t.getLengthSeconds() / 60 + ":"
                            + String.format("%02d", t.getLengthSeconds() % 60))
                    .toList());
        } else if (p instanceof DVD d) {
            discType = d.getDiscType() == null ? null : d.getDiscType().name();
            director = d.getDirector();
            runtime = d.getRuntime();
            studio = d.getStudio();
            language = d.getLanguage();
            subtitles = d.getSubtitles();
            genre = d.getGenre();
            releaseDate = text(d.getReleaseDate());
        }
        return new ProductFormDTO(p.getType().name(), p.getTitle(), p.getCategory(), p.getDescription(),
                p.getImageUrl(), p.getBarcode(), p.getHeight(), p.getWidth(), p.getLength(), p.getWeight(),
                p.getOriginalValue(), p.getCurrentPrice(), p.getQtyStock(), null,
                authors, coverType, publisher, publicationDate, numberOfPages, language, genre,
                editorInChief, issueNumber, publicationFrequency, issn, sections,
                artists, recordLabel, tracks, releaseDate,
                discType, director, runtime, studio, subtitles);
    }

    /** Checks the input and builds the product; throws InvalidProductDataException on the first error. */
    public Product toEntity() {
        ProductType productType = parseEnum(ProductType.class, type, "Product type");
        Product p = Product.newInstance(productType);
        p.setTitle(required(title, "Title"));
        p.setCategory(required(category, "Category"));
        p.setDescription(required(description, "Description"));
        p.setImageUrl(blankToNull(imageUrl));
        p.setBarcode(required(barcode, "Barcode"));
        p.setHeight(positive(height, "Height"));
        p.setWidth(positive(width, "Width"));
        p.setLength(positive(length, "Length"));
        p.setWeight(positive(weight, "Weight"));
        int original = (int) positive(originalValue == null ? null : originalValue.doubleValue(), "Original value");
        if (currentPrice == null) {
            throw new InvalidProductDataException("Current price is required.");
        }
        if (!Product.isPriceInRange(original, currentPrice)) {
            throw new InvalidProductDataException("Current price must be between 60% and 120% of the original value.");
        }
        p.setOriginalValue(original);
        p.setCurrentPrice(currentPrice);
        if (qtyStock == null || qtyStock < 0) {
            throw new InvalidProductDataException("Quantity in stock must be 0 or more.");
        }
        p.setQtyStock(qtyStock);

        if (p instanceof Book b) {
            List<String> names = splitList(authors, ",");
            if (names.isEmpty()) {
                throw new InvalidProductDataException("Enter at least one author.");
            }
            names.forEach(name -> b.getAuthors().add(new BookAuthor(name)));
            b.setCoverType(parseEnum(CoverType.class, coverType, "Cover type"));
            b.setPublisher(required(publisher, "Publisher"));
            b.setPublicationDate(requiredDate(publicationDate, "Publication date"));
            b.setNumberOfPages(optionalPositive(numberOfPages, "Number of pages"));
            b.setLanguage(blankToNull(language));
            b.setGenre(blankToNull(genre));
        } else if (p instanceof Newspaper n) {
            n.setEditorInChief(required(editorInChief, "Editor-in-chief"));
            n.setPublisher(required(publisher, "Publisher"));
            n.setPublicationDate(requiredDate(publicationDate, "Publication date"));
            n.setIssueNumber(optionalPositive(issueNumber, "Issue number"));
            n.setPublicationFrequency(blankToNull(publicationFrequency));
            n.setIssn(blankToNull(issn));
            n.setLanguage(blankToNull(language));
            splitList(sections, "\n").forEach(title -> n.getSections().add(new Section(title)));
        } else if (p instanceof CD c) {
            c.setArtists(required(artists, "Artists"));
            c.setRecordLabel(required(recordLabel, "Record label"));
            c.setGenre(required(genre, "Genre"));
            c.setReleaseDate(optionalDate(releaseDate, "Release date"));
            List<String> lines = splitList(tracks, "\n");
            if (lines.isEmpty()) {
                throw new InvalidProductDataException("Enter at least one track.");
            }
            for (int i = 0; i < lines.size(); i++) {
                c.getTracks().add(parseTrack(i + 1, lines.get(i)));
            }
        } else if (p instanceof DVD d) {
            d.setDiscType(parseEnum(DiscType.class, discType, "Disc type"));
            d.setDirector(required(director, "Director"));
            Integer minutes = optionalPositive(runtime, "Runtime");
            if (minutes == null) {
                throw new InvalidProductDataException("Runtime is required.");
            }
            d.setRuntime(minutes);
            d.setStudio(required(studio, "Studio"));
            d.setLanguage(required(language, "Language"));
            d.setSubtitles(required(subtitles, "Subtitles"));
            d.setGenre(blankToNull(genre));
            d.setReleaseDate(optionalDate(releaseDate, "Release date"));
        }
        return p;
    }

    private static Track parseTrack(int trackNo, String line) {
        String[] parts = line.split("\\|");
        String[] time = parts.length == 2 ? parts[1].trim().split(":") : new String[0];
        try {
            if (parts[0].isBlank() || time.length != 2) {
                throw new NumberFormatException();
            }
            int seconds = Integer.parseInt(time[0].trim()) * 60 + Integer.parseInt(time[1].trim());
            if (seconds <= 0) {
                throw new NumberFormatException();
            }
            Track track = new Track(parts[0].trim(), seconds);
            track.setTrackNo(trackNo);
            return track;
        } catch (NumberFormatException e) {
            throw new InvalidProductDataException(
                    "Track " + trackNo + " must look like \"Title | 3:45\".");
        }
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidProductDataException(field + " is required.");
        }
        return value.trim();
    }

    private static double positive(Double value, String field) {
        if (value == null || value <= 0) {
            throw new InvalidProductDataException(field + " must be greater than 0.");
        }
        return value;
    }

    private static Integer optionalPositive(Integer value, String field) {
        if (value != null && value <= 0) {
            throw new InvalidProductDataException(field + " must be greater than 0.");
        }
        return value;
    }

    private static LocalDate requiredDate(String value, String field) {
        return optionalDate(required(value, field), field);
    }

    private static LocalDate optionalDate(String value, String field) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidProductDataException(field + " must be a valid date (yyyy-MM-dd).");
        }
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String field) {
        try {
            return Enum.valueOf(type, required(value, field).toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidProductDataException(field + " is not valid.");
        }
    }

    private static List<String> splitList(String value, String separator) {
        if (value == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.stream(value.split(separator)).map(String::trim).filter(s -> !s.isEmpty()).toList());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String text(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
