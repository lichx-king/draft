package backend.entities.product;

/*
 * SOLID (Lab 12):
 *   - No significant SOLID issues identified.
 */

/*
 * Coupling:
 *   - No outgoing dependencies on other project classes.
 *   - ProductHistory: Data coupling. Defines immutable enum constants for product audit actions.
 * Cohesion: Functional. Represents a single domain enumeration of allowed product history actions.
 */

/** Action recorded in ProductHistory. */
public enum HistoryAction {
    ADD, EDIT, DELETE, DEACTIVATE
}
