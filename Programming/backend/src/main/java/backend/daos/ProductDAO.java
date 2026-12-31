package backend.daos;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import backend.daos.producttype.IProductTypeTable;
import backend.dto.SearchCriteria;
import backend.entities.product.Product;
import backend.entities.product.ProductFactory;
import backend.entities.product.ProductType;
import backend.exceptions.InvalidProductDataException;
import backend.utils.ProductTypeRegistry;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Context. Reads and writes the Product table and delegates type-specific subtype tables
 *     to the IProductTypeTable strategy of each ProductType.
 *   - Purpose: Book, Newspaper, CD and DVD are never named here, so adding a new product type does
 *     not modify this DAO.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Improved. Subtype table SQL moved to IProductTypeTable strategies and search WHERE
 *     clause generation moved to ProductSearchQuery.
 *   - OCP: Conforms. A new product type registers a new IProductTypeTable bean without editing
 *     ProductDAO.
 *   - ISP, DIP: Conforms. Implements narrow role interfaces (IProductReader, IProductCreator,
 *     IProductEditor, IProductRemover) and translates JDBC DuplicateKeyException at the DAO boundary.
 */
/*
 * Coupling:
 *   - IProductTypeTable, ProductTypeRegistry: Stamp coupling. Passes the product entity to the
 *     strategy matching its ProductType.
 *   - Product: Stamp coupling. insertProduct() and updateProduct() persist whole entities; rows are
 *     mapped back into entities created via ProductFactory.
 *   - ProductFactory: Data coupling. Passes only ProductType.
 *   - SearchCriteria, ProductSearchQuery: Stamp coupling. Builds parameterized SQL conditions.
 *   - InvalidProductDataException: Data coupling. Translates duplicate barcode violations.
 * Cohesion: Communicational. Coordinates SQL operations on the Product root table across narrow
 *   read/write port interfaces.
 */
/** Reads and writes Product and delegates subtype tables to IProductTypeTable strategies (Lab 06, 4.11.1). */
@Repository
public class ProductDAO implements IProductReader, IProductCreator, IProductEditor, IProductRemover, IProductStockUpdater {

    private static final String PRODUCT_COLUMNS = "id, title, type, category, description, imageUrl, barcode, "
            + "height, width, length, weight, originalValue, currentPrice, qtyStock, isActive, createdBy, "
            + "createdAt, updatedAt";

    private final JdbcTemplate jdbcTemplate;
    /** Strategy pattern: one IProductTypeTable per product type, collected by Spring. */
    private final ProductTypeRegistry<IProductTypeTable> typeTables;

    public ProductDAO(JdbcTemplate jdbcTemplate, List<IProductTypeTable> typeTables) {
        this.jdbcTemplate = jdbcTemplate;
        this.typeTables = new ProductTypeRegistry<>(typeTables, IProductTypeTable::supportedType);
    }

    @Override
    public List<Product> getRandomProducts(int count) {
        return jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product WHERE isActive = TRUE ORDER BY RAND() LIMIT ?",
                (rs, rowNum) -> mapProduct(rs), count);
    }

    @Override
    public List<Product> findProducts(SearchCriteria criteria) {
        ProductSearchQuery query = ProductSearchQuery.of(criteria);
        List<Object> args = new ArrayList<>(query.args());
        args.add(criteria.getPageSize());
        args.add(criteria.getOffset());
        return jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product" + query.where() + " ORDER BY title, id LIMIT ? OFFSET ?",
                (rs, rowNum) -> mapProduct(rs), args.toArray());
    }

    @Override
    public int countProducts(SearchCriteria criteria) {
        ProductSearchQuery query = ProductSearchQuery.of(criteria);
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Product" + query.where(), Integer.class,
                query.args().toArray());
        return count == null ? 0 : count;
    }

    @Override
    public Optional<Product> findProductById(int productId) {
        Optional<Product> found = jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product WHERE id = ?",
                (rs, rowNum) -> mapProduct(rs), productId).stream().findFirst();
        found.ifPresent(product -> typeTables.get(product.getType()).load(product));
        return found;
    }

    @Override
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

    @Override
    public List<Product> findAll(int page, int pageSize) {
        return jdbcTemplate.query(
                "SELECT " + PRODUCT_COLUMNS + " FROM Product ORDER BY id DESC LIMIT ? OFFSET ?",
                (rs, rowNum) -> mapProduct(rs), pageSize, (page - 1) * pageSize);
    }

    @Override
    public int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Product", Integer.class);
        return count == null ? 0 : count;
    }

    // ------------------------------------------------------------------ writes (UC11-UC13)

    /** Inserts the product, its subtype row and its child rows; returns the new id. */
    @Override
    public int insertProduct(Product product, int managerId) {
        KeyHolder key = new GeneratedKeyHolder();
        try {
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
        } catch (DuplicateKeyException e) {
            throw duplicateBarcode(product.getBarcode());
        }
        int productId = key.getKey().intValue();
        product.setId(productId);
        typeTables.get(product.getType()).insert(product);
        return productId;
    }

    /** Updates the product, its subtype row and replaces its child rows. The type never changes. */
    @Override
    public void updateProduct(Product product) {
        try {
            jdbcTemplate.update("UPDATE Product SET title = ?, category = ?, description = ?, imageUrl = ?, barcode = ?, "
                    + "height = ?, width = ?, length = ?, weight = ?, originalValue = ?, currentPrice = ?, qtyStock = ? "
                    + "WHERE id = ?",
                    product.getTitle(), product.getCategory(), product.getDescription(), product.getImageUrl(),
                    product.getBarcode(), product.getHeight(), product.getWidth(), product.getLength(), product.getWeight(),
                    product.getOriginalValue(), product.getCurrentPrice(), product.getQtyStock(), product.getId());
        } catch (DuplicateKeyException e) {
            throw duplicateBarcode(product.getBarcode());
        }
        IProductTypeTable typeTable = typeTables.get(product.getType());
        typeTable.delete(product.getId());
        typeTable.insert(product);
    }

    private static InvalidProductDataException duplicateBarcode(String barcode) {
        return new InvalidProductDataException("barcode",
                "Barcode " + barcode + " is already used by another product.");
    }

    /** Takes sold items out of stock (Place Order). Stock never goes below 0; the manager reviews such orders. */
    @Override
    public void decreaseStock(int productId, int quantity) {
        jdbcTemplate.update("UPDATE Product SET qtyStock = GREATEST(qtyStock - ?, 0) WHERE id = ?", quantity, productId);
    }

    /** Deletes a product whose stock is 0; subtype and child rows go with it (ON DELETE CASCADE). */
    @Override
    public void delete(int productId) {
        jdbcTemplate.update("DELETE FROM Product WHERE id = ?", productId);
    }

    /** Takes a product off sale; used instead of delete while it still has stock. */
    @Override
    public void deactivate(int productId) {
        jdbcTemplate.update("UPDATE Product SET isActive = FALSE WHERE id = ?", productId);
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product product = ProductFactory.create(ProductType.valueOf(rs.getString("type")));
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
}
