package backend.entities.product;

import java.time.LocalDateTime;

/*
 * SOLID (Lab 12):
 *   - No significant SOLID issues identified.
 */

/*
 * Coupling:
 *   - No outgoing dependencies on other project classes.
 *   - StockAdjustmentDAO: Data coupling. The constructor and getters exchange only primitive
 *     numbers, strings and timestamps.
 * Cohesion: Functional. Encapsulates a stock adjustment record together with its core validation
 *   rules (non-zero quantityChange and non-blank reason).
 */

/** Manual stock change with its mandatory reason (table StockAdjustment). */
public class StockAdjustment {

    private int id;
    private final int productId;
    private final int pmId;
    private final int quantityChange;
    private final int qtyAfter;
    private final String reason;
    private LocalDateTime createdAt = LocalDateTime.now();

    public StockAdjustment(int productId, int pmId, int quantityChange, int qtyAfter, String reason) {
        if (quantityChange == 0) {
            throw new IllegalArgumentException("quantityChange must not be 0");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("reason must not be blank");
        }
        this.productId = productId;
        this.pmId = pmId;
        this.quantityChange = quantityChange;
        this.qtyAfter = qtyAfter;
        this.reason = reason;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductId() { return productId; }
    public int getPmId() { return pmId; }
    public int getQuantityChange() { return quantityChange; }
    public int getQtyAfter() { return qtyAfter; }
    public String getReason() { return reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
