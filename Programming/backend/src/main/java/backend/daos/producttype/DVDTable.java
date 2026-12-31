package backend.daos.producttype;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import backend.entities.product.DVD;
import backend.entities.product.DiscType;
import backend.entities.product.Product;
import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeTable for DVD.
 *   - Purpose: Keeps the SQL of DVD in one class instead of one branch in each
 *     instanceof chain of ProductDAO.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only reads and writes the DVD tables. The column format "HD-DVD" is
 *     converted here, no longer in the entity DiscType.
 *   - LSP: Conforms. It can replace any other IProductTypeTable for its own type.
 */
/*
 * Coupling:
 *   - DVD, DiscType: Stamp coupling. Fills and reads whole entities.
 *   - JdbcTemplate, SqlDates: Data coupling. Pass SQL, simple values and dates.
 * Cohesion: Functional. Stores the type-specific data of one product type.
 */
/** Table DVD. */
@Component
class DVDTable implements IProductTypeTable {

    private final JdbcTemplate jdbcTemplate;

    DVDTable(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.DVD;
    }

    @Override
    public void load(Product product) {
        DVD dvd = (DVD) product;
        jdbcTemplate.query("SELECT * FROM DVD WHERE product_id = ?", rs -> {
            dvd.setDiscType(toDiscType(rs.getString("discType")));
            dvd.setDirector(rs.getString("director"));
            dvd.setRuntime(rs.getInt("runtime"));
            dvd.setStudio(rs.getString("studio"));
            dvd.setLanguage(rs.getString("language"));
            dvd.setSubtitles(rs.getString("subtitles"));
            dvd.setGenre(rs.getString("genre"));
            dvd.setReleaseDate(SqlDates.read(rs, "releaseDate"));
        }, dvd.getId());
    }

    @Override
    public void insert(Product product) {
        DVD dvd = (DVD) product;
        jdbcTemplate.update("INSERT INTO DVD (product_id, discType, director, runtime, studio, language, subtitles, "
                + "genre, releaseDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                dvd.getId(), toColumn(dvd.getDiscType()), dvd.getDirector(), dvd.getRuntime(), dvd.getStudio(),
                dvd.getLanguage(), dvd.getSubtitles(), dvd.getGenre(), SqlDates.write(dvd.getReleaseDate()));
    }

    @Override
    public void delete(int productId) {
        jdbcTemplate.update("DELETE FROM DVD WHERE product_id = ?", productId);
    }

    /** The column stores HD_DVD as 'HD-DVD'. */
    private static DiscType toDiscType(String column) {
        return DiscType.valueOf(column.replace('-', '_'));
    }

    private static String toColumn(DiscType discType) {
        return discType.name().replace('_', '-');
    }
}
