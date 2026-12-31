/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. The file only holds the states of the Product List screen.
 */
/*
 * Coupling:
 *   - None: No dependency. ProductListScreen uses its values (data coupling).
 * Cohesion: Functional. Lists the states of one screen.
 */
/** States of the Product List screen. */
export enum ListState {
  LOADING = 'LOADING',
  BROWSING = 'BROWSING',
  /** The store has no active product. */
  NO_PRODUCTS = 'NO_PRODUCTS',
  RESULTS = 'RESULTS',
  NO_RESULTS = 'NO_RESULTS',
  ERROR = 'ERROR',
}
