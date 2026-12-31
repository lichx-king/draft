package backend.daos;

/*
 * Design Decision (Narrow repository interface, no GoF pattern):
 *   - Rationale: AddProductService and UpdateProductService only record manual stock adjustments.
 *     A single-method interface decouples both services from JdbcTemplate and StockAdjustmentDAO.
 */
/*
 * SOLID:
 *   - ISP: Conforms. Callers use its only method.
 *   - DIP: Conforms. Services depend on this abstraction rather than StockAdjustmentDAO.
 */
/*
 * Coupling:
 *   - None: Exchanges only primitive numbers and a reason string (data coupling).
 * Cohesion: Functional. Single operation: persist a stock adjustment record.
 */
/** Stock adjustment persistence contract for UC11-UC12. */
public interface IStockAdjustmentRepository {

    void record(int productId, int managerId, int quantityChange, int qtyAfter, String reason);
}
