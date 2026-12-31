package backend.entities.order;

/*
 * Coupling:
 *   - No outgoing coupling.
 *   - Order, OrderDAO, InvoiceDTO, PlaceOrderController (users): Data coupling. It is created from five simple
 *     values and read field by field.
 * Cohesion: Functional. A record of one purchased line; its only behaviour is the line total.
 */
/** A product line of an order; title and price are kept as they were at purchase time. */
public record OrderItem(Integer productId, String productTitle, int quantity, int unitPrice, double unitWeight) {

    public int getLineTotal() {
        return unitPrice * quantity;
    }
}
