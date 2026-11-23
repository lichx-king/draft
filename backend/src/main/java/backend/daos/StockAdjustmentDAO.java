package backend.daos;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Manual stock changes with their reason (table StockAdjustment). */
@Repository
public class StockAdjustmentDAO {

    private final JdbcTemplate jdbcTemplate;

    public StockAdjustmentDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void record(int productId, int managerId, int quantityChange, int qtyAfter, String reason) {
        jdbcTemplate.update("INSERT INTO StockAdjustment (product_id, pm_id, quantityChange, qtyAfter, reason) "
                + "VALUES (?, ?, ?, ?, ?)", productId, managerId, quantityChange, qtyAfter, reason);
    }
}
