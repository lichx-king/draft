/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. The file only holds the states of a product detail screen.
 */
/*
 * Coupling:
 *   - None: No dependency. ProductDetailScreen and ManagerProductDetailScreen use its values (data
 *     coupling).
 * Cohesion: Functional. Lists the states of one kind of screen.
 */
/** States of the Product Detail screen, Customer and Product Manager view. */
export enum DetailState {
  LOADING = 'LOADING',
  LOADED = 'LOADED',
  NOT_FOUND = 'NOT_FOUND',
  ERROR = 'ERROR',
}
