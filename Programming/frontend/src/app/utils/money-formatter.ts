/*
 * Coupling:
 *   - Screens that show prices: Data coupling. formatVnd() takes one number and returns a string.
 * Cohesion: Functional. One rule: how an amount in VND is written.
 */
/** Formats amounts as in the Screen Standardization ("229,000 VND"). */
export class MoneyFormatter {
  static formatVnd(amount: number): string {
    return Math.round(amount).toLocaleString('en-US') + ' VND';
  }
}
