package backend.dto;

import backend.entities.product.Product;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only describes one row of the catalog table.
 */
/*
 * Coupling:
 *   - ProductSummaryDTO: Data coupling. Calls super(product) and adds two fields; does not touch
 *     the protected fields of the parent.
 *   - Product: Stamp coupling. Receives the whole entity and reads the summary fields, the stock
 *     and the status.
 * Cohesion: Functional. Describes one row of the Manage Product Catalog table.
 */
/** Row of the Manage Product Catalog table: ProductSummaryDTO plus stock and status. */
public class ManagedProductDTO extends ProductSummaryDTO {

    private final int qtyStock;
    private final boolean active;

    private ManagedProductDTO(Product product) {
        super(product);
        this.qtyStock = product.getQtyStock();
        this.active = product.isActive();
    }

    public static ManagedProductDTO fromEntity(Product product) {
        return new ManagedProductDTO(product);
    }

    public int getQtyStock() { return qtyStock; }
    public boolean isActive() { return active; }
}
