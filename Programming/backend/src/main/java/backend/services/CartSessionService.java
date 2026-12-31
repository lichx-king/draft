package backend.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import backend.daos.IProductReader;
import backend.entities.cart.Cart;
import backend.entities.cart.CartItem;
import backend.entities.product.Product;
import jakarta.servlet.http.HttpSession;

/*
 * SOLID (Lab 12 -> Refactored for UC06 & UC08):
 *   - SRP: Conforms. Manages session cart storage and refreshes cart lines against current product data.
 *   - ISP & DIP: Conforms. Depends only on the read-only IProductReader interface rather than the
 *     concrete 15-method ProductDAO.
 */
/*
 * Coupling:
 *   - IProductReader: Data coupling. Passes product ID set to findProductsByIds().
 *   - Cart, CartItem, HttpSession: Stamp coupling. Stores/clears the "cart" attribute in HttpSession.
 * Cohesion: Functional. All operations manage the customer's session shopping cart.
 */
/** Manages the HTTP-session shopping cart and refreshes its items from IProductReader. */
@Service
public class CartSessionService implements ICartSessionService {

    private static final String CART_SESSION_KEY = "cart";

    private final IProductReader productReader;

    public CartSessionService(IProductReader productReader) {
        this.productReader = productReader;
    }

    @Override
    public Cart getOrCreateCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    @Override
    public List<CartItem> loadItems(HttpSession session) {
        Cart cart = getOrCreateCart(session);
        Map<Integer, Integer> lines = cart.snapshot();
        Map<Integer, Product> products = productReader.findProductsByIds(lines.keySet());
        List<CartItem> items = new ArrayList<>();
        lines.forEach((id, quantity) -> {
            Product product = products.get(id);
            if (product == null || !product.isActive()) {
                cart.removeItem(id);
            } else {
                items.add(new CartItem(product, quantity));
            }
        });
        return items;
    }

    @Override
    public void emptyCart(HttpSession session) {
        if (session != null && session.getAttribute(CART_SESSION_KEY) instanceof Cart cart) {
            cart.empty();
        }
    }
}
