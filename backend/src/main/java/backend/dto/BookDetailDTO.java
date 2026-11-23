package backend.dto;

import java.time.LocalDate;
import java.util.List;

import backend.entities.product.Book;
import backend.entities.product.BookAuthor;
import backend.entities.product.CoverType;

/** Detail of a book. */
public class BookDetailDTO extends ProductDetailDTO {

    private final List<String> authors;
    private final String coverType;
    private final String publisher;
    private final LocalDate publicationDate;
    private final Integer numberOfPages;
    private final String language;
    private final String genre;

    public BookDetailDTO(Book book) {
        copyCommonFields(book);
        authors = book.getAuthors().stream().map(BookAuthor::getName).toList();
        coverType = book.getCoverType() == CoverType.HARDCOVER ? "Hardcover" : "Paperback";
        publisher = book.getPublisher();
        publicationDate = book.getPublicationDate();
        numberOfPages = book.getNumberOfPages();
        language = book.getLanguage();
        genre = book.getGenre();
    }

    @Override
    protected DetailSectionDTO buildTypeSpecificSection() {
        return new DetailSectionDTO("Book details")
                .addRow("Author(s)", authors)
                .addRow("Cover type", coverType)
                .addRow("Publisher", publisher)
                .addRow("Publication date", publicationDate)
                .addRow("Number of pages", numberOfPages)
                .addRow("Language", language)
                .addRow("Genre", genre);
    }

    public List<String> getAuthors() { return authors; }
    public String getCoverType() { return coverType; }
    public String getPublisher() { return publisher; }
    public LocalDate getPublicationDate() { return publicationDate; }
    public Integer getNumberOfPages() { return numberOfPages; }
    public String getLanguage() { return language; }
    public String getGenre() { return genre; }
}
