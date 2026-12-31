package backend.entities.order;

/*
 * Coupling:
 *   - No outgoing coupling.
 *   - Order, OrderDAO (users): Data coupling. OrderDAO stores the status by its name and rebuilds it with
 *     valueOf(), so renaming a constant would break the saved rows.
 * Cohesion: Functional. One enumeration, the life cycle of an order.
 */
/** UNPAID exists only in memory (PendingOrderStore); the database stores the other three. */
public enum OrderStatus {
    UNPAID, PENDING_PROCESSING, APPROVED, REJECTED
}
