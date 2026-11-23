import { MoneyFormatter } from '../utils/money-formatter';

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
