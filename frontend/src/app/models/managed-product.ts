import { ProductSummary } from './product-summary';

/** Row of the Manage Product Catalog table: a ProductSummary plus stock and status. */
export class ManagedProduct extends ProductSummary {
  constructor(
    id: number,
    title: string,
    type: string,
    category: string,
    currentPrice: number,
    imageUrl: string | null,
    public qtyStock: number,
    public active: boolean,
  ) {
    super(id, title, type, category, currentPrice, imageUrl);
  }

  static override fromJson(json: any): ManagedProduct {
    return new ManagedProduct(
      json.id, json.title, json.type, json.category, json.currentPrice, json.imageUrl ?? null, json.qtyStock, json.active,
    );
  }

  getStatusLabel(): string {
    return this.active ? 'Active' : 'Deactivated';
  }
}
