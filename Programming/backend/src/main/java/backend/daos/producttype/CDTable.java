package backend.daos.producttype;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import backend.entities.product.CD;
import backend.entities.product.Product;
import backend.entities.product.ProductType;
import backend.entities.product.Track;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Concrete strategy of IProductTypeTable for CD.
 *   - Purpose: Keeps the SQL of CD and Track in one class instead of one branch in each
 *     instanceof chain of ProductDAO.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only reads and writes the CD tables.
 *   - LSP: Conforms. It can replace any other IProductTypeTable for its own type.
 */
/*
 * Coupling:
 *   - CD, Track: Stamp coupling. Fills and reads whole entities.
 *   - JdbcTemplate, SqlDates: Data coupling. Pass SQL, simple values and dates.
 * Cohesion: Functional. Stores the type-specific data of one product type.
 */
/** Tables CD and Track. */
@Component
class CDTable implements IProductTypeTable {

    private final JdbcTemplate jdbcTemplate;

    CDTable(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ProductType supportedType() {
        return ProductType.CD;
    }

    @Override
    public void load(Product product) {
        CD cd = (CD) product;
        jdbcTemplate.query("SELECT * FROM CD WHERE product_id = ?", rs -> {
            cd.setArtists(rs.getString("artists"));
            cd.setRecordLabel(rs.getString("recordLabel"));
            cd.setGenre(rs.getString("genre"));
            cd.setReleaseDate(SqlDates.read(rs, "releaseDate"));
        }, cd.getId());
        jdbcTemplate.query("SELECT id, trackNo, title, lengthSeconds FROM Track WHERE product_id = ? ORDER BY trackNo",
                rs -> {
                    Track track = new Track(rs.getString("title"), rs.getInt("lengthSeconds"));
                    track.setId(rs.getInt("id"));
                    track.setTrackNo(rs.getInt("trackNo"));
                    cd.getTracks().add(track);
                }, cd.getId());
    }

    @Override
    public void insert(Product product) {
        CD cd = (CD) product;
        jdbcTemplate.update("INSERT INTO CD (product_id, artists, recordLabel, genre, releaseDate) "
                + "VALUES (?, ?, ?, ?, ?)", cd.getId(), cd.getArtists(), cd.getRecordLabel(), cd.getGenre(),
                SqlDates.write(cd.getReleaseDate()));
        for (Track track : cd.getTracks()) {
            jdbcTemplate.update("INSERT INTO Track (product_id, trackNo, title, lengthSeconds) VALUES (?, ?, ?, ?)",
                    cd.getId(), track.getTrackNo(), track.getTitle(), track.getLengthSeconds());
        }
    }

    @Override
    public void delete(int productId) {
        jdbcTemplate.update("DELETE FROM CD WHERE product_id = ?", productId);
    }
}
