package backend.entities.order;

/** UNPAID exists only in memory (PendingOrderStore); the database stores the other three. */
public enum OrderStatus {
    UNPAID, PENDING_PROCESSING, APPROVED, REJECTED
}
