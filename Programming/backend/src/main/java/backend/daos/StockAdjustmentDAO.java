package backend.daos;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP, ISP: Conforms. Single focused operation used by all callers.
 *   - DIP: Conforms. Implements IStockAdjustmentRepository so UC11-UC12 services depend on the
 *     abstraction instead of this JDBC repository.
 */
/*
 * Coupling:
 *   - No outgoing dependencies on other project classes besides IStockAdjustmentRepository.
 *   - AddProductService, UpdateProductService: Data coupling via IStockAdjustmentRepository.
 * Cohesion: Functional. Contains a single method record() dedicated to inserting a stock
 *   adjustment row into StockAdjustment.
 */

/** Manual stock changes with their reason (table StockAdjustment). */
@Repository
public class StockAdjustmentDAO implements IStockAdjustmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public StockAdjustmentDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void record(int productId, int managerId, int quantityChange, int qtyAfter, String reason) {
        jdbcTemplate.update("INSERT INTO StockAdjustment (product_id, pm_id, quantityChange, qtyAfter, reason) "
                + "VALUES (?, ?, ?, ?, ?)", productId, managerId, quantityChange, qtyAfter, reason);
    }
}
