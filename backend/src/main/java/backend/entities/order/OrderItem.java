package backend.entities.order;

/** A product line of an order; title and price are kept as they were at purchase time. */
public record OrderItem(Integer productId, String productTitle, int quantity, int unitPrice, double unitWeight) {

    public int getLineTotal() {
        return unitPrice * quantity;
    }
}
