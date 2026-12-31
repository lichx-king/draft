package backend.daos;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import backend.entities.product.HistoryAction;

/*
 * Design Decision (Parameterized query + repository interface, no GoF pattern):
 *   - Rationale: Replacing hard-coded quota actions and CURDATE() with explicit method parameters
 *     solves the SRP violation cleanly. Adding a Specification or Query Builder pattern for a single
 *     COUNT query would introduce unnecessary abstraction.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Only reads and writes ProductHistory rows; quota actions and cutoff time are
 *     decided by DeleteProductService and passed in as parameters.
 *   - DIP: Conforms. Implements IProductHistoryRepository so services do not depend on JdbcTemplate.
 */
/*
 * Coupling:
 *   - HistoryAction: Data coupling. Converts enum constants to action names for SQL storage/filtering.
 *   - AddProductService, UpdateProductService, DeleteProductService: Data coupling via
 *     IProductHistoryRepository.
 * Cohesion: Communicational. record() and countActionsSince() both access the ProductHistory table.
 */

/** History of product additions, edits and deletions (table ProductHistory). */
@Repository
public class ProductHistoryDAO implements IProductHistoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductHistoryDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Record a DELETE before deleting the product so the audit log keeps the product id/title. */
    @Override
    public void record(int productId, String productTitle, int managerId, HistoryAction action, String details) {
        jdbcTemplate.update("INSERT INTO ProductHistory (product_id, productTitle, pm_id, action, details) "
                + "VALUES (?, ?, ?, ?, ?)", productId, productTitle, managerId, action.name(), details);
    }

    /** Counts audit records of the manager for the given actions since the provided timestamp. */
    @Override
    public int countActionsSince(int managerId, Collection<HistoryAction> actions, LocalDateTime since) {
        if (actions == null || actions.isEmpty()) {
            return 0;
        }
        String placeholders = String.join(", ", Collections.nCopies(actions.size(), "?"));
        List<Object> args = new ArrayList<>(actions.size() + 2);
        args.add(managerId);
        for (HistoryAction action : actions) {
            args.add(action.name());
        }
        args.add(Timestamp.valueOf(since));
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM ProductHistory WHERE pm_id = ? AND action IN (" + placeholders
                        + ") AND createdAt >= ?",
                Integer.class, args.toArray());
        return count == null ? 0 : count;
    }
}
