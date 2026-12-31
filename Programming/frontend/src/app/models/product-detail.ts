import { MoneyFormatter } from '../utils/money-formatter';

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. The file only describes one product detail answer.
 */
/*
 * Coupling:
 *   - DetailSection, ProductStockInfo: Data coupling. ProductDetail.fromJson() passes each part of
 *     the JSON to their fromJson().
 *   - MoneyFormatter: Data coupling. formatVnd() takes one number.
 *   - ProductDetailDTO (backend): Data coupling. Mirrors the JSON of a product detail.
 * Cohesion: Functional. The four types describe one product detail answer and its sections.
 */
/** One label / value pair (Detail Row of the UI kit). */
export interface DetailRow {
  label: string;
  value: string;
}

/** One titled group of label / value rows on the detail screen. */
export class DetailSection {
  constructor(public title: string, public rows: DetailRow[] = []) {}

  static fromJson(json: any): DetailSection {
    return new DetailSection(json.title, (json.rows ?? []).map((r: any) => ({ label: r.label, value: r.value })));
  }
}

/** Original value, stock and status (Product Manager view only). */
export class ProductStockInfo {
  constructor(public originalValue: number, public qtyStock: number, public active: boolean) {}

  static fromJson(json: any): ProductStockInfo {
    return new ProductStockInfo(json.originalValue, json.qtyStock, json.active);
  }

  getStatusLabel(): string {
    return this.active ? 'Active' : 'Deactivated';
  }
}

/** All the information of a product, already split into display sections by the server. */
export class ProductDetail {
  constructor(
    public id: number,
    public title: string,
    public type: string,
    public category: string,
    public currentPrice: number,
    public imageUrl: string | null = null,
    public sections: DetailSection[] = [],
    public stockInfo: ProductStockInfo | null = null,
  ) {}

  static fromJson(json: any): ProductDetail {
    return new ProductDetail(
      json.id,
      json.title,
      json.type,
      json.category,
      json.currentPrice,
      json.imageUrl ?? null,
      (json.sections ?? []).map(DetailSection.fromJson),
      json.stockInfo ? ProductStockInfo.fromJson(json.stockInfo) : null,
    );
  }

  getFormattedPrice(): string {
    return MoneyFormatter.formatVnd(this.currentPrice);
  }

  isManagerView(): boolean {
    return this.stockInfo !== null;
  }
}
