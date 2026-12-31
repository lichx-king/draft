package backend.controls;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import backend.daos.IProductReader;
import backend.dto.CartDTO;
import backend.entities.product.Product;
import backend.exceptions.InvalidProductDataException;
import backend.exceptions.ProductNotFoundException;
import backend.services.ICartSessionService;
import jakarta.servlet.http.HttpSession;

/*
 * SOLID (Lab 12 -> Refactored for UC06):
 *   - SRP: Conforms (fixed). Serves only the /api/cart REST endpoints; session cart storage and item
 *     refreshing moved to CartSessionService.
 *   - ISP & DIP: Conforms (fixed). Depends on narrow IProductReader and ICartSessionService interfaces
 *     instead of concrete ProductDAO, and no longer exposes package-private helpers to other controllers.
 */
/*
 * Coupling:
 *   - IProductReader: Data coupling. Passes productId to findProductById().
 *   - ICartSessionService: Stamp/Data coupling. Delegates session cart mutations and item loading.
 *   - CartDTO: Stamp coupling. Maps CartItem list to JSON response.
 * Cohesion: Functional. Exposes the four customer shopping-cart HTTP operations of UC06.
 */
/** UC06 View & modify cart: thin REST controller over ICartSessionService and IProductReader. */
@RestController
public class CartController {

    private final IProductReader productReader;
    private final ICartSessionService cartService;

    public CartController(IProductReader productReader, ICartSessionService cartService) {
        this.productReader = productReader;
        this.cartService = cartService;
    }

    public record AddToCartRequest(int productId, int quantity) {
    }

    public record QuantityRequest(int quantity) {
    }

    @GetMapping("/api/cart")
    public CartDTO getCart(HttpSession session) {
        return CartDTO.fromItems(cartService.loadItems(session));
    }

    @PostMapping("/api/cart/items")
    public CartDTO addToCart(@RequestBody AddToCartRequest request, HttpSession session) {
        if (request.quantity() <= 0) {
            throw new InvalidProductDataException("The quantity must be at least 1.");
        }
        productReader.findProductById(request.productId()).filter(Product::isActive)
                .orElseThrow(() -> new ProductNotFoundException(request.productId()));
        cartService.getOrCreateCart(session).addItem(request.productId(), request.quantity());
        return getCart(session);
    }

    @PutMapping("/api/cart/items/{productId:\\d+}")
    public CartDTO updateQuantity(@PathVariable int productId, @RequestBody QuantityRequest request, HttpSession session) {
        if (request.quantity() < 0) {
            throw new InvalidProductDataException("The quantity cannot be negative.");
        }
        cartService.getOrCreateCart(session).updateQuantity(productId, request.quantity());
        return getCart(session);
    }

    @DeleteMapping("/api/cart/items/{productId:\\d+}")
    public CartDTO removeItem(@PathVariable int productId, HttpSession session) {
        cartService.getOrCreateCart(session).removeItem(productId);
        return getCart(session);
    }
}
