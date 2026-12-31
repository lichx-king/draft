package backend.dto;

import java.util.List;

import backend.entities.cart.CartItem;

/*
 * Coupling:
 *   - CartItem: Stamp coupling. fromItems(List<CartItem>) and CartItemDTO.fromItem(CartItem) take whole items;
 *     only some product fields (id, title, image, price, stock) are copied.
 *   - Product: Stamp coupling. Reached through CartItem.product(); only five getters are called.
 *   - StockShortageDTO users (InsufficientStockException, PlaceOrderController): Data coupling. The record is
 *     created from four simple values.
 * Cohesion: Communicational. CartDTO, CartItemDTO and StockShortageDTO all describe cart lines against the stock,
 *   but StockShortageDTO is an error detail of the order flow, not part of the cart screen response.
 */
/** The cart screen (UI-03a): lines, total quantity, total excl. VAT and whether any line lacks stock. */
public record CartDTO(List<CartItemDTO> items, int totalQuantity, int totalExcludingVat, boolean hasInsufficientStock) {

    public record CartItemDTO(int productId, String title, String imageUrl, int unitPrice, int quantity,
            int availableStock, boolean insufficient, int missingQuantity, int lineTotal) {

        static CartItemDTO fromItem(CartItem item) {
            return new CartItemDTO(item.product().getId(), item.product().getTitle(), item.product().getImageUrl(),
                    item.product().getCurrentPrice(), item.quantity(), item.product().getQtyStock(),
                    item.getLackingQuantity() > 0, item.getLackingQuantity(), item.getLineTotal());
        }
    }

    /** A product whose stock is lower than the quantity in the cart. */
    public record StockShortageDTO(int productId, String title, int requested, int available) {
    }

    public static CartDTO fromItems(List<CartItem> items) {
        return new CartDTO(items.stream().map(CartItemDTO::fromItem).toList(),
                items.stream().mapToInt(CartItem::quantity).sum(),
                items.stream().mapToInt(CartItem::getLineTotal).sum(),
                items.stream().anyMatch(i -> i.getLackingQuantity() > 0));
    }
}
