package backend.entities.cart;

import backend.entities.product.Product;

/** A cart line with the current product data. */
public record CartItem(Product product, int quantity) {

    public int getLineTotal() {
        return product.getCurrentPrice() * quantity;
    }

    public int getLackingQuantity() {
        return Math.max(0, quantity - product.getQtyStock());
    }
}
