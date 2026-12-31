import { MoneyFormatter } from '../utils/money-formatter';

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only describes one product card.
 *   - LSP: Conforms. ManagedProduct can replace it; it only adds the stock and the status.
 */
/*
 * Coupling:
 *   - MoneyFormatter: Data coupling. formatVnd() takes one number.
 *   - ProductSummaryDTO (backend): Data coupling. Mirrors the JSON of a product card.
 *   - ManagedProduct: Data coupling. The subclass passes simple values to the constructor.
 * Cohesion: Functional. Describes one product card and formats its price.
 */
/** Product shown on a product card or in a table row (read-only data). */
export class ProductSummary {
  constructor(
    public id: number,
    public title: string,
    public type: string,
    public category: string,
    public currentPrice: number,
    public imageUrl: string | null = null,
  ) {}

  static fromJson(json: any): ProductSummary {
    return new ProductSummary(json.id, json.title, json.type, json.category, json.currentPrice, json.imageUrl ?? null);
  }

  getFormattedPrice(): string {
    return MoneyFormatter.formatVnd(this.currentPrice);
  }
}
