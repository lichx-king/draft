package backend.daos;

import java.util.Optional;

import backend.entities.product.Product;

/*
 * Design Decision (Narrow repository interface, no GoF pattern):
 *   - Rationale: UC13 only inspects a product's stock/title and deletes or deactivates it. A narrow
 *     interface keeps catalog search and form-save operations out of the deletion service.
 */
/*
 * SOLID:
 *   - ISP: Conforms. Contains only the three operations required by DeleteProductService.
 *   - DIP: Conforms. DeleteProductService depends on this abstraction instead of concrete ProductDAO.
 */
/*
 * Coupling:
 *   - Product: Data coupling on id parameters; returns Optional<Product> for deletability checks.
 * Cohesion: Communicational. All three operations act on a single Product during UC13 removal.
 */
/** Product removal persistence contract for UC13. */
public interface IProductRemover {

    /** Loads a product of any status by id, or empty when not found. */
    Optional<Product> findProductById(int productId);

    /** Permanently deletes a product with zero stock. */
    void delete(int productId);

    /** Deactivates a product that still has stock instead of deleting it. */
    void deactivate(int productId);
}
