package backend.daos;

import java.util.Optional;

import backend.entities.product.Product;

/*
 * Design Decision (Narrow repository interface, no GoF pattern):
 *   - Rationale: UC12 only loads a product by id and persists updates. Splitting this role out of
 *     ProductDAO avoids pulling browse, search, checkout stock or delete methods into edit code.
 */
/*
 * SOLID:
 *   - ISP: Conforms. Contains only the two operations used by UpdateProductService.
 *   - DIP: Conforms. UpdateProductService depends on this interface instead of concrete ProductDAO.
 */
/*
 * Coupling:
 *   - Product: Data coupling on findProductById(id); Stamp coupling on updateProduct(product).
 * Cohesion: Communicational. Both operations read or write a single Product for UC12 editing.
 */
/** Product edit persistence contract for UC12. */
public interface IProductEditor {

    /** Loads a product of any status with its type-specific data, or empty when not found. */
    Optional<Product> findProductById(int productId);

    /**
     * Updates a product, its subtype row and child rows.
     * Translates duplicate-barcode storage errors into InvalidProductDataException.
     */
    void updateProduct(Product product);
}
