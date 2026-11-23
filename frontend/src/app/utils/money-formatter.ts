/** Formats amounts as in the Screen Standardization ("229,000 VND"). */
export class MoneyFormatter {
  static formatVnd(amount: number): string {
    return Math.round(amount).toLocaleString('en-US') + ' VND';
  }
}
