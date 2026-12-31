package backend.entities.product;

/*
 * SOLID (Lab 12):
 *   - No significant SOLID issues identified.
 */

/*
 * Coupling:
 *   - No outgoing dependencies on other project classes.
 *   - Product, ProductFormDTO, ProductDAO, UpdateProductController, the strategies per product type:
 *     Data coupling. Exchanged as an immutable enum value representing the product category.
 *   - ProductFactory: Control coupling. It switches on this value to pick a subclass.
 * Cohesion: Functional. Defines a single domain enumeration of supported product types.
 */

/** Kind of product (column Product.type). */
public enum ProductType {
    BOOK, NEWSPAPER, CD, DVD
}
