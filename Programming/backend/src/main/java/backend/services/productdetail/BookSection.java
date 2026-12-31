package backend.services.productdetail;

import org.springframework.stereotype.Component;

import backend.dto.DetailSectionDTO;
import backend.entities.product.Book;
import backend.entities.product.BookAuthor;
import backend.entities.product.CoverType;
import backend.entities.product.Product;
import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeSection for BOOK.
 *   - Purpose: Lists the rows of "Book details" in one class; DetailSectionBuilder formats them.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only chooses the rows of one product type.
 *   - LSP: Conforms. It can replace any other IProductTypeSection for its own type.
 */
/*
 * Coupling:
 *   - Book, BookAuthor, CoverType: Stamp coupling. Reads every book field and the author names.
 *   - DetailSectionBuilder: Data coupling. Passes labels and simple values.
 * Cohesion: Functional. Describes one product type on the detail screen.
 */
/** "Book details" section. */
@Component
class BookSection implements IProductTypeSection {

    @Override
    public ProductType supportedType() {
        return ProductType.BOOK;
    }

    @Override
    public DetailSectionDTO build(Product product) {
        Book book = (Book) product;
        return new DetailSectionBuilder("Book details")
                .list("Author(s)", book.getAuthors().stream().map(BookAuthor::getName).toList())
                .text("Cover type", book.getCoverType() == CoverType.HARDCOVER ? "Hardcover" : "Paperback")
                .text("Publisher", book.getPublisher())
                .date("Publication date", book.getPublicationDate())
                .number("Number of pages", book.getNumberOfPages())
                .text("Language", book.getLanguage())
                .text("Genre", book.getGenre())
                .build();
    }
}
