package backend.dto;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only holds the stock information of a product.
 */
/*
 * Coupling:
 *   - None: No dependency. ProductDetailAssembler creates it with three simple values (data coupling).
 * Cohesion: Functional. Holds the original value, the stock and the status of one product.
 */
/** Original value, stock and status (Product Manager view only). */
public class ProductStockInfoDTO {

    private final int originalValue;
    private final int qtyStock;
    private final boolean active;

    public ProductStockInfoDTO(int originalValue, int qtyStock, boolean active) {
        this.originalValue = originalValue;
        this.qtyStock = qtyStock;
        this.active = active;
    }

    public int getOriginalValue() { return originalValue; }
    public int getQtyStock() { return qtyStock; }
    public boolean isActive() { return active; }
}
