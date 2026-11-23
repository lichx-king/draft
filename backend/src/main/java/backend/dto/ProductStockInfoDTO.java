package backend.dto;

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
