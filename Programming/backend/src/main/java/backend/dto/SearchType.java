package backend.dto;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only lists the search criteria.
 */
/*
 * Coupling:
 *   - None: No dependency. SearchCriteria, SearchProductsController and ProductSearchQuery use its
 *     values as data.
 * Cohesion: Functional. Lists the two search criteria.
 */
/** Search by title or by category. */
public enum SearchType {
    TITLE, CATEGORY
}
