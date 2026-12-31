package backend.daos.producttype;

import backend.entities.product.Product;
import backend.entities.product.ProductType;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Strategy interface. One implementation per product type reads and writes the table of
 *     that type and its child tables; ProductDAO is the context.
 *   - Purpose: Replaces the two instanceof chains of ProductDAO over Book, Newspaper, CD and DVD. A
 *     new product type adds one class here and ProductDAO does not change.
 */
/*
 * SOLID:
 *   - OCP: Conforms. New product types are added as new implementations.
 *   - DIP: Conforms. ProductDAO depends on this interface, not on the tables of each type.
 */
/*
 * Coupling:
 *   - Product: Stamp coupling. Receives the whole product; each strategy casts it to its own type.
 *   - ProductType: Data coupling. Tells which type the strategy serves.
 * Cohesion: Functional. Stores the type-specific data of one product type.
 */
/** Storage of the data that only one product type has. The product row itself belongs to ProductDAO. */
public interface IProductTypeTable {

    ProductType supportedType();

    /** Fills the product, read from the Product table, with its type-specific data. */
    void load(Product product);

    /** Inserts the type-specific row and its child rows. */
    void insert(Product product);

    /** Deletes the type-specific row; its child rows go with it (ON DELETE CASCADE). */
    void delete(int productId);
}
