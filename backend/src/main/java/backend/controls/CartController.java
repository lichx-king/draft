package backend.controls;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.ProductDAO;
import backend.dto.CartDTO;
import backend.entities.cart.Cart;
import backend.entities.cart.CartItem;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.ProductNotFoundException;
import jakarta.servlet.http.HttpSession;

/** UC06 View cart: the cart lives in the HTTP session; prices and stock are read again on every call. */
@RestController
public class CartController {

    private static final String CART = "cart";

    private final ProductDAO productDAO;

    public CartController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    public record AddToCartRequest(int productId, int quantity) {
    }

    public record QuantityRequest(int quantity) {
    }

    @GetMapping("/api/cart")
    public CartDTO getCart(HttpSession session) {
        return CartDTO.fromItems(loadItems(session));
    }

    @PostMapping("/api/cart/items")
    public CartDTO addToCart(@RequestBody AddToCartRequest request, HttpSession session) {
        if (request.quantity() <= 0) {
            throw new InvalidProductDataException("The quantity must be at least 1.");
        }
        productDAO.findProductById(request.productId()).filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(request.productId()));
        cart(session).addItem(request.productId(), request.quantity());
        return getCart(session);
    }

    @PutMapping("/api/cart/items/{productId:\\d+}")
    public CartDTO updateQuantity(@PathVariable int productId, @RequestBody QuantityRequest request, HttpSession session) {
        if (request.quantity() < 0) {
            throw new InvalidProductDataException("The quantity cannot be negative.");
        }
        cart(session).updateQuantity(productId, request.quantity());
        return getCart(session);
    }

    @DeleteMapping("/api/cart/items/{productId:\\d+}")
    public CartDTO removeItem(@PathVariable int productId, HttpSession session) {
        cart(session).removeItem(productId);
        return getCart(session);
    }

    /** Cart lines with current data; products deleted or taken off sale leave the cart. */
    List<CartItem> loadItems(HttpSession session) {
        Cart cart = cart(session);
        Map<Integer, Integer> lines = cart.snapshot();
        Map<Integer, Product> products = productDAO.findProductsByIds(lines.keySet());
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

    void emptyCart(HttpSession session) {
        cart(session).empty();
    }

    private Cart cart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(CART);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART, cart);
        }
        return cart;
    }
}
