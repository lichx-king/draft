package backend.entities.product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Book (table Book, type = BOOK). */
public class Book extends Product {

    private List<BookAuthor> authors = new ArrayList<>();
    private CoverType coverType;
    private String publisher;
    private LocalDate publicationDate;
    private Integer numberOfPages;
    private String language;
    private String genre;

    @Override
    public ProductType getType() {
        return ProductType.BOOK;
    }

    public void addAuthor(BookAuthor author) {
        authors.add(author);
    }

    public List<BookAuthor> getAuthors() { return authors; }
    public void setAuthors(List<BookAuthor> authors) { this.authors = authors; }
    public CoverType getCoverType() { return coverType; }
    public void setCoverType(CoverType coverType) { this.coverType = coverType; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public LocalDate getPublicationDate() { return publicationDate; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }
    public Integer getNumberOfPages() { return numberOfPages; }
    public void setNumberOfPages(Integer numberOfPages) { this.numberOfPages = numberOfPages; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
}
