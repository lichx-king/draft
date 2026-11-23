package backend.dto;

import backend.entities.product.Product;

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
