package backend.daos;

import java.time.LocalDateTime;
import java.util.Collection;

import backend.entities.product.HistoryAction;

/*
 * Design Decision (Repository interface with policy parameters, no GoF pattern):
 *   - Rationale: Passing the counted HistoryAction values and cutoff timestamp moves deletion-quota
 *     policy back to DeleteProductService without introducing a query-builder pattern for one query.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Defines generic audit recording and action counting without business quota rules.
 *   - DIP: Conforms. Services depend on this interface instead of the JDBC ProductHistoryDAO.
 */
/*
 * Coupling:
 *   - HistoryAction: Data coupling. Uses the domain enum instead of raw action strings.
 * Cohesion: Communicational. Both operations access the ProductHistory audit log.
 */
/** Audit history persistence contract for UC11-UC13. */
public interface IProductHistoryRepository {

    /** Records an ADD, EDIT, DELETE or DEACTIVATE action in ProductHistory. */
    void record(int productId, String productTitle, int managerId, HistoryAction action, String details);

    /** Counts history entries for a manager matching any of the given actions since the cutoff time. */
    int countActionsSince(int managerId, Collection<HistoryAction> actions, LocalDateTime since);
}
