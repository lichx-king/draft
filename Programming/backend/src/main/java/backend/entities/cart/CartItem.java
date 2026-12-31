package backend.entities.cart;

import backend.entities.product.Product;

/*
 * Coupling:
 *   - Product: Stamp coupling. The whole Product is kept; only getCurrentPrice() and getQtyStock() are used.
 *     product() also hands the mutable entity to CartDTO and PlaceOrderController (potential content coupling).
 * Cohesion: Communicational. getLineTotal() and getLackingQuantity() compute different values from the same
 *   product and quantity.
 */
/** A cart line with the current product data. */
public record CartItem(Product product, int quantity) {

    public int getLineTotal() {
        return product.getCurrentPrice() * quantity;
    }

    public int getLackingQuantity() {
        return Math.max(0, quantity - product.getQtyStock());
    }
}
