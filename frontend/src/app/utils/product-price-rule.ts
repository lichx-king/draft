/** Utility kiểm tra quy tắc giá 60% - 120% của AIMS */
export class ProductPriceRule {
  public static readonly MIN_RATIO = 0.6;
  public static readonly MAX_RATIO = 1.2;

  static isValid(originalValue: number, currentPrice: number): boolean {
    if (!originalValue || !currentPrice) return false;
    return currentPrice >= originalValue * this.MIN_RATIO && currentPrice <= originalValue * this.MAX_RATIO;
  }
}