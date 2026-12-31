/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only lists the search criteria.
 */
/*
 * Coupling:
 *   - SearchType (backend): Data coupling. The literal is sent as a query parameter.
 * Cohesion: Functional. Lists the two search criteria.
 */
/** Search by title or by category. */
export enum SearchType {
  TITLE = 'TITLE',
  CATEGORY = 'CATEGORY',
}
