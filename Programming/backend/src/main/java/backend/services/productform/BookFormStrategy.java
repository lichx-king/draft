package backend.services.productform;

import static backend.services.productform.ProductFormFieldValidator.blankToNull;
import static backend.services.productform.ProductFormFieldValidator.formatDate;
import static backend.services.productform.ProductFormFieldValidator.optionalPositive;
import static backend.services.productform.ProductFormFieldValidator.parseEnum;
import static backend.services.productform.ProductFormFieldValidator.required;
import static backend.services.productform.ProductFormFieldValidator.requiredDate;
import static backend.services.productform.ProductFormFieldValidator.splitList;

import java.util.List;

import org.springframework.stereotype.Component;

import backend.dto.ProductFormDTO;
import backend.dto.ProductFormDTOBuilder;
import backend.entities.product.Book;
import backend.entities.product.BookAuthor;
import backend.entities.product.CoverType;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.exceptions.InvalidProductDataException;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: ConcreteStrategy for ProductType.BOOK.
 *   - Purpose: Isolates Book form validation, entity population and ProductFormDTOBuilder mapping
 *     so ProductFormMapper does not reference Book directly.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Handles only Book-specific form mapping rules.
 *   - OCP: Conforms. Registered automatically by Spring into ProductTypeRegistry.
 */
/*
 * Coupling:
 *   - Book, BookAuthor, CoverType: Data/Stamp coupling; populates authors through Book.addAuthor()
 *     instead of mutating the internal list directly.
 * Cohesion: Functional. Bidirectional form mapping for Book entities.
 */
@Component
public class BookFormStrategy implements IProductTypeFormStrategy {

    @Override
    public ProductType supportedType() {
        return ProductType.BOOK;
    }

    @Override
    public void populateEntity(ProductFormDTO form, Product product) {
        Book book = (Book) product;
        List<String> names = splitList(form.authors(), ",");
        if (names.isEmpty()) {
            throw new InvalidProductDataException("Enter at least one author.");
        }
        names.forEach(name -> book.addAuthor(new BookAuthor(name)));
        book.setCoverType(parseEnum(CoverType.class, form.coverType(), "Cover type"));
        book.setPublisher(required(form.publisher(), "Publisher"));
        book.setPublicationDate(requiredDate(form.publicationDate(), "Publication date"));
        book.setNumberOfPages(optionalPositive(form.numberOfPages(), "Number of pages"));
        book.setLanguage(blankToNull(form.language()));
        book.setGenre(blankToNull(form.genre()));
    }

    @Override
    public void fillForm(Product product, ProductFormDTOBuilder builder) {
        Book book = (Book) product;
        builder.authors(String.join(", ", book.getAuthors().stream().map(BookAuthor::getName).toList()))
                .coverType(book.getCoverType() == null ? null : book.getCoverType().name())
                .publisher(book.getPublisher())
                .publicationDate(formatDate(book.getPublicationDate()))
                .numberOfPages(book.getNumberOfPages())
                .language(book.getLanguage())
                .genre(book.getGenre());
    }
}
