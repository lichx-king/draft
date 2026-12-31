package backend.entities.product;

/*
 * Design Decision (Simple Factory instead of GoF Factory Method / Abstract Factory):
 *   - Rationale: Creating a product is one line per type, so a hierarchy of creators would only add
 *     classes. The switch has no default branch: adding a literal to ProductType does not compile
 *     until this method handles it, so a type cannot be forgotten.
 */
/*
 * SOLID:
 *   - SRP: Conforms. It only decides which subclass to create; Product no longer does.
 *   - DIP: Conforms. Product does not name its subclasses any more; only this class knows them.
 */
/*
 * Coupling:
 *   - ProductType: Control coupling. The type decides which subclass is created.
 *   - Book, Newspaper, CD, DVD: Data coupling. Calls their constructors without arguments.
 * Cohesion: Functional. One operation: create an empty product of a type.
 */
/** Creates products by type; used by ProductDAO (rows) and ProductFormMapper (forms). */
public final class ProductFactory {

    private ProductFactory() {
    }

    /** Creates an empty product of the given type. */
    public static Product create(ProductType type) {
        return switch (type) {
            case BOOK -> new Book();
            case NEWSPAPER -> new Newspaper();
            case CD -> new CD();
            case DVD -> new DVD();
        };
    }
}
