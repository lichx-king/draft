package backend.services;

import java.util.List;

import backend.entities.cart.Cart;
import backend.entities.cart.CartItem;
import jakarta.servlet.http.HttpSession;

/*
 * SOLID (SRP, ISP, DIP Service Interface for UC06 & UC08):
 *   - Role: Narrow session-cart contract separating cart persistence/refresh from CartController's
 *     REST endpoints so PlaceOrderController and OrderSettlementService never depend on CartController.
 */
/** Session-backed shopping cart access shared by cart, checkout and payment-settlement services. */
public interface ICartSessionService {

    Cart getOrCreateCart(HttpSession session);

    /** Loads active cart lines refreshed against current product prices and stock; drops inactive items. */
    List<CartItem> loadItems(HttpSession session);

    void emptyCart(HttpSession session);
}
