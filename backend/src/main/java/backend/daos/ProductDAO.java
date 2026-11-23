package backend.daos;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import backend.dto.PriceRange;
import backend.dto.SearchCriteria;
import backend.dto.SearchType;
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

/**
 * Reads and writes Product and its subtype tables with JdbcTemplate (Lab 06, 4.11.1).
 * This file holds the read operations (UC View Product Detail &amp; Search). The write
 * operations (insert, update, delete, deactivate, decreaseStock) are added by UC CUD Product
 * and Place Order.
 */
@Repository
public class ProductDAO {

    private static final String PRODUCT_COLUMNS = "id, title, type, category, description, imageUrl, barcode, "
            + "height, width, length, weight, originalValue, currentPrice, qtyStock, isActive, createdBy, "
            + "createdAt, updatedAt";

    private final JdbcTemplate jdbcTemplate;

    public ProductDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Up to count random active products (Product columns only). */
    public List<Product> getRandomProducts(int count) {
        return jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product WHERE isActive = TRUE ORDER BY RAND() LIMIT ?",
                (rs, rowNum) -> mapProduct(rs), count);
    }

    /** One page of active products matching keyword, search type and price range. */
    public List<Product> findProducts(SearchCriteria criteria) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(criteria, args);
        args.add(criteria.getPageSize());
        args.add(criteria.getOffset());
        return jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product" + where + " ORDER BY title, id LIMIT ? OFFSET ?",
                (rs, rowNum) -> mapProduct(rs), args.toArray());
    }

    /** Number of active products matching the criteria. */
    public int countProducts(SearchCriteria criteria) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(criteria, args);
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Product" + where, Integer.class,
                args.toArray());
        return count == null ? 0 : count;
    }

    /** The product with its type-specific data, or empty. Any status. */
    public Optional<Product> findProductById(int productId) {
        Optional<Product> found = jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product WHERE id = ?",
                (rs, rowNum) -> mapProduct(rs), productId).stream().findFirst();
        found.ifPresent(this::loadTypeSpecificData);
        return found;
    }

    /** Several products by ID (Product columns only), e.g. to refresh the cart. */
    public Map<Integer, Product> findProductsByIds(Collection<Integer> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Collections.emptyMap();
        }
        String placeholders = String.join(",", Collections.nCopies(productIds.size(), "?"));
        Map<Integer, Product> result = new LinkedHashMap<>();
        jdbcTemplate.query("SELECT " + PRODUCT_COLUMNS + " FROM Product WHERE id IN (" + placeholders + ")",
                (rs, rowNum) -> mapProduct(rs), productIds.toArray())
                .forEach(product -> result.put(product.getId(), product));
        return result;
    }

    /** One page of all products (any status) for the Manage Product Catalog screen. */
    public List<Product> findAll(int page, int pageSize) {
        return jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product ORDER BY id DESC LIMIT ? OFFSET ?",
                (rs, rowNum) -> mapProduct(rs), pageSize, (page - 1) * pageSize);
    }

    public int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Product", Integer.class);
        return count == null ? 0 : count;
    }

    // ------------------------------------------------------------------ writes (UC11-UC13)

    /** Inserts the product, its subtype row and its child rows; returns the new id. */
    public int insertProduct(Product product, int managerId) {
        KeyHolder key = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO Product (title, type, category, description, imageUrl, barcode, height, width, length, "
                            + "weight, originalValue, currentPrice, qtyStock, isActive, createdBy) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, product.getTitle());
            ps.setString(2, product.getType().name());
            ps.setString(3, product.getCategory());
            ps.setString(4, product.getDescription());
            ps.setString(5, product.getImageUrl());
            ps.setString(6, product.getBarcode());
            ps.setDouble(7, product.getHeight());
            ps.setDouble(8, product.getWidth());
            ps.setDouble(9, product.getLength());
            ps.setDouble(10, product.getWeight());
            ps.setInt(11, product.getOriginalValue());
            ps.setInt(12, product.getCurrentPrice());
            ps.setInt(13, product.getQtyStock());
            ps.setInt(14, managerId);
            return ps;
        }, key);
        int productId = key.getKey().intValue();
        product.setId(productId);
        insertTypeSpecificData(product);
        return productId;
    }

    /** Updates the product, its subtype row and replaces its child rows. The type never changes. */
    public void updateProduct(Product product) {
        jdbcTemplate.update("UPDATE Product SET title = ?, category = ?, description = ?, imageUrl = ?, barcode = ?, "
                + "height = ?, width = ?, length = ?, weight = ?, originalValue = ?, currentPrice = ?, qtyStock = ? "
                + "WHERE id = ?",
                product.getTitle(), product.getCategory(), product.getDescription(), product.getImageUrl(),
                product.getBarcode(), product.getHeight(), product.getWidth(), product.getLength(), product.getWeight(),
                product.getOriginalValue(), product.getCurrentPrice(), product.getQtyStock(), product.getId());
        // The subtype row cascades its child rows (authors, sections, tracks) on delete.
        jdbcTemplate.update("DELETE FROM " + product.getType().name() + " WHERE product_id = ?", product.getId());
        insertTypeSpecificData(product);
    }

    /** Takes sold items out of stock (Place Order). Stock never goes below 0; the manager reviews such orders. */
    public void decreaseStock(int productId, int quantity) {
        jdbcTemplate.update("UPDATE Product SET qtyStock = GREATEST(qtyStock - ?, 0) WHERE id = ?", quantity, productId);
    }

    /** Deletes a product whose stock is 0; subtype and child rows go with it (ON DELETE CASCADE). */
    public void delete(int productId) {
        jdbcTemplate.update("DELETE FROM Product WHERE id = ?", productId);
    }

    /** Takes a product off sale; used instead of delete while it still has stock. */
    public void deactivate(int productId) {
        jdbcTemplate.update("UPDATE Product SET isActive = FALSE WHERE id = ?", productId);
    }

    private void insertTypeSpecificData(Product product) {
        int id = product.getId();
        if (product instanceof Book b) {
            jdbcTemplate.update("INSERT INTO Book (product_id, coverType, publisher, publicationDate, numberOfPages, "
                    + "language, genre) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    id, b.getCoverType().name(), b.getPublisher(), sqlDate(b.getPublicationDate()),
                    b.getNumberOfPages(), b.getLanguage(), b.getGenre());
            for (BookAuthor author : b.getAuthors()) {
                jdbcTemplate.update("INSERT INTO BookAuthor (product_id, name, dob) VALUES (?, ?, ?)",
                        id, author.getName(), sqlDate(author.getDob()));
            }
        } else if (product instanceof Newspaper n) {
            jdbcTemplate.update("INSERT INTO Newspaper (product_id, editorInChief, publisher, publicationDate, "
                    + "issueNumber, publicationFrequency, issn, language) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    id, n.getEditorInChief(), n.getPublisher(), sqlDate(n.getPublicationDate()), n.getIssueNumber(),
                    n.getPublicationFrequency(), n.getIssn(), n.getLanguage());
            for (Section section : n.getSections()) {
                jdbcTemplate.update("INSERT INTO Section (product_id, title, description) VALUES (?, ?, ?)",
                        id, section.getTitle(), section.getDescription());
            }
        } else if (product instanceof CD c) {
            jdbcTemplate.update("INSERT INTO CD (product_id, artists, recordLabel, genre, releaseDate) "
                    + "VALUES (?, ?, ?, ?, ?)", id, c.getArtists(), c.getRecordLabel(), c.getGenre(),
                    sqlDate(c.getReleaseDate()));
            for (Track track : c.getTracks()) {
                jdbcTemplate.update("INSERT INTO Track (product_id, trackNo, title, lengthSeconds) VALUES (?, ?, ?, ?)",
                        id, track.getTrackNo(), track.getTitle(), track.getLengthSeconds());
            }
        } else if (product instanceof DVD d) {
            jdbcTemplate.update("INSERT INTO DVD (product_id, discType, director, runtime, studio, language, subtitles, "
                    + "genre, releaseDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    id, d.getDiscType().toDatabase(), d.getDirector(), d.getRuntime(), d.getStudio(), d.getLanguage(),
                    d.getSubtitles(), d.getGenre(), sqlDate(d.getReleaseDate()));
        }
    }

    private static Date sqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    // ------------------------------------------------------------------ helpers

    /**
     * WHERE clause shared by findProducts() and countProducts(), so the price filter stays
     * correct on every page. Title: FULLTEXT ft_product_title, plus LIKE so that short words
     * and parts of words also match. Category: LIKE. Price: lower bound inclusive, upper exclusive.
     */
    private String buildWhere(SearchCriteria criteria, List<Object> args) {
        StringBuilder where = new StringBuilder(" WHERE isActive = TRUE");
        if (criteria.hasKeyword()) {
            String like = "%" + escapeLike(criteria.getKeyword()) + "%";
            if (criteria.getSearchType() == SearchType.CATEGORY) {
                where.append(" AND category LIKE ?");
                args.add(like);
            } else if (criteria.getKeyword().length() >= 3) {
                where.append(" AND (MATCH(title) AGAINST(? IN NATURAL LANGUAGE MODE) OR title LIKE ?)");
                args.add(criteria.getKeyword());
                args.add(like);
            } else {
                where.append(" AND title LIKE ?");
                args.add(like);
            }
        }
        PriceRange range = criteria.getPriceRange();
        if (range != PriceRange.ALL) {
            where.append(" AND currentPrice >= ?");
            args.add(range.getMinPrice());
            if (range.getMaxPrice() != null) {
                where.append(" AND currentPrice < ?");
                args.add(range.getMaxPrice());
            }
        }
        return where.toString();
    }

    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product product = Product.newInstance(ProductType.valueOf(rs.getString("type")));
        product.setId(rs.getInt("id"));
        product.setTitle(rs.getString("title"));
        product.setCategory(rs.getString("category"));
        product.setDescription(rs.getString("description"));
        product.setImageUrl(rs.getString("imageUrl"));
        product.setBarcode(rs.getString("barcode"));
        product.setHeight(rs.getDouble("height"));
        product.setWidth(rs.getDouble("width"));
        product.setLength(rs.getDouble("length"));
        product.setWeight(rs.getDouble("weight"));
        product.setOriginalValue(rs.getInt("originalValue"));
        product.setCurrentPrice(rs.getInt("currentPrice"));
        product.setQtyStock(rs.getInt("qtyStock"));
        product.setActive(rs.getBoolean("isActive"));
        product.setCreatedBy(rs.getInt("createdBy"));
        product.setCreatedAt(rs.getTimestamp("createdAt").toLocalDateTime());
        product.setUpdatedAt(rs.getTimestamp("updatedAt").toLocalDateTime());
        return product;
    }

    /** Reads the subtype row given by Product.type and its child rows. */
    private void loadTypeSpecificData(Product product) {
        int id = product.getId();
        if (product instanceof Book book) {
            jdbcTemplate.query("SELECT * FROM Book WHERE product_id = ?", rs -> {
                book.setCoverType(CoverType.valueOf(rs.getString("coverType")));
                book.setPublisher(rs.getString("publisher"));
                book.setPublicationDate(date(rs, "publicationDate"));
                book.setNumberOfPages((Integer) rs.getObject("numberOfPages", Integer.class));
                book.setLanguage(rs.getString("language"));
                book.setGenre(rs.getString("genre"));
            }, id);
            jdbcTemplate.query("SELECT id, name, dob FROM BookAuthor WHERE product_id = ? ORDER BY id", rs -> {
                BookAuthor author = new BookAuthor(rs.getString("name"));
                author.setId(rs.getInt("id"));
                author.setDob(date(rs, "dob"));
                book.addAuthor(author);
            }, id);
        } else if (product instanceof Newspaper newspaper) {
            jdbcTemplate.query("SELECT * FROM Newspaper WHERE product_id = ?", rs -> {
                newspaper.setEditorInChief(rs.getString("editorInChief"));
                newspaper.setPublisher(rs.getString("publisher"));
                newspaper.setPublicationDate(date(rs, "publicationDate"));
                newspaper.setIssueNumber((Integer) rs.getObject("issueNumber", Integer.class));
                newspaper.setPublicationFrequency(rs.getString("publicationFrequency"));
                newspaper.setIssn(rs.getString("issn"));
                newspaper.setLanguage(rs.getString("language"));
            }, id);
            jdbcTemplate.query("SELECT id, title, description FROM Section WHERE product_id = ? ORDER BY id", rs -> {
                Section section = new Section(rs.getString("title"));
                section.setId(rs.getInt("id"));
                section.setDescription(rs.getString("description"));
                newspaper.addSection(section);
            }, id);
        } else if (product instanceof CD cd) {
            jdbcTemplate.query("SELECT * FROM CD WHERE product_id = ?", rs -> {
                cd.setArtists(rs.getString("artists"));
                cd.setRecordLabel(rs.getString("recordLabel"));
                cd.setGenre(rs.getString("genre"));
                cd.setReleaseDate(date(rs, "releaseDate"));
            }, id);
            jdbcTemplate.query("SELECT id, trackNo, title, lengthSeconds FROM Track WHERE product_id = ? ORDER BY trackNo",
                    rs -> {
                        Track track = new Track(rs.getString("title"), rs.getInt("lengthSeconds"));
                        track.setId(rs.getInt("id"));
                        track.setTrackNo(rs.getInt("trackNo"));
                        cd.getTracks().add(track);
                    }, id);
        } else if (product instanceof DVD dvd) {
            jdbcTemplate.query("SELECT * FROM DVD WHERE product_id = ?", rs -> {
                dvd.setDiscType(DiscType.fromDatabase(rs.getString("discType")));
                dvd.setDirector(rs.getString("director"));
                dvd.setRuntime(rs.getInt("runtime"));
                dvd.setStudio(rs.getString("studio"));
                dvd.setLanguage(rs.getString("language"));
                dvd.setSubtitles(rs.getString("subtitles"));
                dvd.setGenre(rs.getString("genre"));
                dvd.setReleaseDate(date(rs, "releaseDate"));
            }, id);
        }
    }

    private static LocalDate date(ResultSet rs, String column) throws SQLException {
        Date value = rs.getDate(column);
        return value == null ? null : value.toLocalDate();
    }
}
