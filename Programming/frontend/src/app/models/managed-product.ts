import { ProductSummary } from './product-summary';

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only describes one row of the catalog table.
 */
/*
 * Coupling:
 *   - ProductSummary: Data coupling. Passes simple values to the parent constructor.
 *   - ManagedProductDTO (backend): Data coupling. Mirrors the JSON of a catalog row.
 * Cohesion: Functional. Describes one row of the catalog table and its status label.
 */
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
