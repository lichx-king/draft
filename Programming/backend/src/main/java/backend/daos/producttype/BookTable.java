package backend.daos.producttype;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import backend.entities.product.Book;
import backend.entities.product.BookAuthor;
import backend.entities.product.CoverType;
import backend.entities.product.Product;
import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeTable for BOOK.
 *   - Purpose: Keeps the SQL of Book and BookAuthor in one class instead of one branch in each
 *     instanceof chain of ProductDAO.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only reads and writes the book tables.
 *   - LSP: Conforms. It can replace any other IProductTypeTable for its own type.
 */
/*
 * Coupling:
 *   - Book, BookAuthor, CoverType: Stamp coupling. Fills and reads whole entities.
 *   - JdbcTemplate, SqlDates: Data coupling. Pass SQL, simple values and dates.
 * Cohesion: Functional. Stores the type-specific data of one product type.
 */
/** Tables Book and BookAuthor. */
@Component
class BookTable implements IProductTypeTable {

    private final JdbcTemplate jdbcTemplate;

    BookTable(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.BOOK;
    }

    @Override
    public void load(Product product) {
        Book book = (Book) product;
        jdbcTemplate.query("SELECT * FROM Book WHERE product_id = ?", rs -> {
            book.setCoverType(CoverType.valueOf(rs.getString("coverType")));
            book.setPublisher(rs.getString("publisher"));
            book.setPublicationDate(SqlDates.read(rs, "publicationDate"));
            book.setNumberOfPages(rs.getObject("numberOfPages", Integer.class));
            book.setLanguage(rs.getString("language"));
            book.setGenre(rs.getString("genre"));
        }, book.getId());
        jdbcTemplate.query("SELECT id, name, dob FROM BookAuthor WHERE product_id = ? ORDER BY id", rs -> {
            BookAuthor author = new BookAuthor(rs.getString("name"));
            author.setId(rs.getInt("id"));
            author.setDob(SqlDates.read(rs, "dob"));
            book.addAuthor(author);
        }, book.getId());
    }

    @Override
    public void insert(Product product) {
        Book book = (Book) product;
        jdbcTemplate.update("INSERT INTO Book (product_id, coverType, publisher, publicationDate, numberOfPages, "
                + "language, genre) VALUES (?, ?, ?, ?, ?, ?, ?)",
                book.getId(), book.getCoverType().name(), book.getPublisher(),
                SqlDates.write(book.getPublicationDate()), book.getNumberOfPages(), book.getLanguage(), book.getGenre());
        for (BookAuthor author : book.getAuthors()) {
            jdbcTemplate.update("INSERT INTO BookAuthor (product_id, name, dob) VALUES (?, ?, ?)",
                    book.getId(), author.getName(), SqlDates.write(author.getDob()));
        }
    }

    @Override
    public void delete(int productId) {
        jdbcTemplate.update("DELETE FROM Book WHERE product_id = ?", productId);
    }
}
