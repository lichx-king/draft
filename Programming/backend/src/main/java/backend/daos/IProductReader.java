package backend.daos;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import backend.dto.SearchCriteria;
import backend.entities.product.Product;

/*
 * Design Decision (Narrow interface for ISP and DIP instead of a heavy GoF pattern):
 *   - Rationale: The controllers of UC01-UC04 only read products. A read-only interface is enough to
 *     hide the write methods and the JDBC class from them; no Proxy or Facade is needed.
 */
/*
 * SOLID:
 *   - ISP: Conforms. No write method is visible to a client that only reads.
 *   - DIP: Conforms. Controllers depend on this abstraction; ProductDAO implements it.
 */
/*
 * Coupling:
 *   - SearchCriteria: Stamp coupling. Receives the whole criteria object.
 *   - Product: Stamp coupling. Returns whole products.
 * Cohesion: Communicational. Every operation reads products.
 */
/** Read access to the products, for the use cases that never change them. */
public interface IProductReader {

    /** Up to count random active products (common data only). */
    List<Product> getRandomProducts(int count);

    /** One page of active products matching keyword, search type and price range. */
    List<Product> findProducts(SearchCriteria criteria);

    /** Number of active products matching the criteria. */
    int countProducts(SearchCriteria criteria);

    /** The product with its type-specific data, or empty. Any status. */
    Optional<Product> findProductById(int productId);

    /** Several products by ID (common data only). */
    Map<Integer, Product> findProductsByIds(Collection<Integer> productIds);

    /** One page of all products, any status. */
    List<Product> findAll(int page, int pageSize);

    int countAll();
}
