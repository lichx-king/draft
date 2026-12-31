package backend.entities.product;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. It only lists the disc types; DVDTable converts them to the column format.
 */
/*
 * Coupling:
 *   - No outgoing dependencies on other project classes.
 *   - DVD, ProductFormDTO, DVDTable, DVDSection: Data coupling. Exchanged as immutable enum constants.
 * Cohesion: Functional. Defines a single domain enumeration of DVD disc types.
 */

/** Disc of a DVD. */
public enum DiscType {
    BLURAY, HD_DVD
}
