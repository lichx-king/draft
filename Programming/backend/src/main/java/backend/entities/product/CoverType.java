package backend.entities.product;

/*
 * SOLID (Lab 12):
 *   - No significant SOLID issues identified.
 */

/*
 * Coupling:
 *   - No outgoing dependencies on other project classes.
 *   - Book, ProductFormDTO, BookTable: Data coupling. Exchanged strictly as immutable enum constants.
 * Cohesion: Functional. Defines a single domain enumeration of book cover types.
 */

/** Cover of a book. */
public enum CoverType {
    PAPERBACK, HARDCOVER
}
