/*
 * SOLID (Lab 12):
 *   - No significant SOLID issues identified.
 */

/*
 * Coupling:
 *   - No outgoing dependencies on other project modules.
 *   - ProductFormComponent: Data coupling. isValid(originalValue, currentPrice) takes only two
 *     primitive numbers and returns a boolean.
 * Cohesion: Functional. Encapsulates the 60%-120% price range constants and validation check in
 *   a single focused rule class.
 */

/** Utility kiểm tra quy tắc giá 60% - 120% của AIMS */
export class ProductPriceRule {
  public static readonly MIN_RATIO = 0.6;
  public static readonly MAX_RATIO = 1.2;

  static isValid(originalValue: number, currentPrice: number): boolean {
    if (!originalValue || !currentPrice) return false;
    return currentPrice >= originalValue * this.MIN_RATIO && currentPrice <= originalValue * this.MAX_RATIO;
  }
}