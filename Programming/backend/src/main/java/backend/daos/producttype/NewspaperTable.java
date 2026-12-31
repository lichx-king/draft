package backend.daos.producttype;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import backend.entities.product.Newspaper;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.entities.product.Section;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeTable for NEWSPAPER.
 *   - Purpose: Keeps the SQL of Newspaper and Section in one class instead of one branch in each
 *     instanceof chain of ProductDAO.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only reads and writes the newspaper tables.
 *   - LSP: Conforms. It can replace any other IProductTypeTable for its own type.
 */
/*
 * Coupling:
 *   - Newspaper, Section: Stamp coupling. Fills and reads whole entities.
 *   - JdbcTemplate, SqlDates: Data coupling. Pass SQL, simple values and dates.
 * Cohesion: Functional. Stores the type-specific data of one product type.
 */
/** Tables Newspaper and Section. */
@Component
class NewspaperTable implements IProductTypeTable {

    private final JdbcTemplate jdbcTemplate;

    NewspaperTable(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.NEWSPAPER;
    }

    @Override
    public void load(Product product) {
        Newspaper newspaper = (Newspaper) product;
        jdbcTemplate.query("SELECT * FROM Newspaper WHERE product_id = ?", rs -> {
            newspaper.setEditorInChief(rs.getString("editorInChief"));
            newspaper.setPublisher(rs.getString("publisher"));
            newspaper.setPublicationDate(SqlDates.read(rs, "publicationDate"));
            newspaper.setIssueNumber(rs.getObject("issueNumber", Integer.class));
            newspaper.setPublicationFrequency(rs.getString("publicationFrequency"));
            newspaper.setIssn(rs.getString("issn"));
            newspaper.setLanguage(rs.getString("language"));
        }, newspaper.getId());
        jdbcTemplate.query("SELECT id, title, description FROM Section WHERE product_id = ? ORDER BY id", rs -> {
            Section section = new Section(rs.getString("title"));
            section.setId(rs.getInt("id"));
            section.setDescription(rs.getString("description"));
            newspaper.addSection(section);
        }, newspaper.getId());
    }

    @Override
    public void insert(Product product) {
        Newspaper newspaper = (Newspaper) product;
        jdbcTemplate.update("INSERT INTO Newspaper (product_id, editorInChief, publisher, publicationDate, "
                + "issueNumber, publicationFrequency, issn, language) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                newspaper.getId(), newspaper.getEditorInChief(), newspaper.getPublisher(),
                SqlDates.write(newspaper.getPublicationDate()), newspaper.getIssueNumber(),
                newspaper.getPublicationFrequency(), newspaper.getIssn(), newspaper.getLanguage());
        for (Section section : newspaper.getSections()) {
            jdbcTemplate.update("INSERT INTO Section (product_id, title, description) VALUES (?, ?, ?)",
                    newspaper.getId(), section.getTitle(), section.getDescription());
        }
    }

    @Override
    public void delete(int productId) {
        jdbcTemplate.update("DELETE FROM Newspaper WHERE product_id = ?", productId);
    }
}
