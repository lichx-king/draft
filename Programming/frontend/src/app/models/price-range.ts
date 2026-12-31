/*
 * SOLID (Lab 12):
 *   - OCP: Issue, accepted. It copies the ranges of the backend PriceRange; a new range requires
 *     editing both. The reason is given in the backend class.
 */
/*
 * Coupling:
 *   - PriceRange (backend): Data coupling. Only the code is sent; the codes must stay equal to the
 *     server enum.
 * Cohesion: Functional. Lists the price range chips with their labels and bounds.
 */
/** Price range chips of the filter row. Static instances play the role of an enumeration with data. */
export class PriceRange {
  static readonly ALL = new PriceRange('ALL', 'All prices', 0, null);
  static readonly UNDER_100K = new PriceRange('UNDER_100K', 'Under 100,000 VND', 0, 100000);
  static readonly FROM_100K_TO_300K = new PriceRange('FROM_100K_TO_300K', '100,000 – 300,000 VND', 100000, 300000);
  static readonly FROM_300K_TO_500K = new PriceRange('FROM_300K_TO_500K', '300,000 – 500,000 VND', 300000, 500000);
  static readonly OVER_500K = new PriceRange('OVER_500K', 'Over 500,000 VND', 500000, null);

  private constructor(
    public readonly code: string,
    public readonly label: string,
    public readonly minPrice: number,
    public readonly maxPrice: number | null,
  ) {}

  /** All ranges in display order. */
  static values(): PriceRange[] {
    return [PriceRange.ALL, PriceRange.UNDER_100K, PriceRange.FROM_100K_TO_300K, PriceRange.FROM_300K_TO_500K, PriceRange.OVER_500K];
  }
}
