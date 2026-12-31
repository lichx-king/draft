package backend.daos;

import backend.entities.product.Product;

/*
 * Design Decision (Narrow repository interface, no GoF pattern):
 *   - Rationale: UC11 only needs to insert a product. Exposing one focused interface instead of a
 *     Facade or Proxy keeps the dependency minimal and lets AddProductService be tested without JDBC.
 */
/*
 * SOLID:
 *   - ISP: Conforms. Exposes only the single write operation needed by AddProductService.
 *   - DIP: Conforms. High-level product creation depends on this abstraction rather than ProductDAO.
 */
/*
 * Coupling:
 *   - Product: Stamp coupling. Receives the validated Product entity to persist.
 * Cohesion: Functional. Single operation: persist a new product.
 */
/** Product creation persistence contract for UC11. */
public interface IProductCreator {

    /**
     * Persists a new product, its subtype row and child rows, returning the generated id.
     * Translates duplicate-barcode storage errors into InvalidProductDataException.
     */
    int insertProduct(Product product, int managerId);
}
