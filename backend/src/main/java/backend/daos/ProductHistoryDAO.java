package backend.daos;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** History of product additions, edits and deletions (table ProductHistory). */
@Repository
public class ProductHistoryDAO {

    private final JdbcTemplate jdbcTemplate;

    public ProductHistoryDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** action: ADD, EDIT, DELETE or DEACTIVATE. Record a DELETE before deleting the product. */
    public void record(int productId, String productTitle, int managerId, String action, String details) {
        jdbcTemplate.update("INSERT INTO ProductHistory (product_id, productTitle, pm_id, action, details) "
                + "VALUES (?, ?, ?, ?, ?)", productId, productTitle, managerId, action, details);
    }

    /** Products the manager deleted or deactivated since midnight. */
    public int countDeletionsToday(int managerId) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ProductHistory WHERE pm_id = ? "
                + "AND action IN ('DELETE', 'DEACTIVATE') AND createdAt >= CURDATE()", Integer.class, managerId);
        return count == null ? 0 : count;
    }
}
