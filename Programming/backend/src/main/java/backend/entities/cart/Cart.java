package backend.entities.cart;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Coupling:
 *   - No outgoing coupling: only JDK collections are used.
 *   - CartController (caller): Data coupling. The methods take product ids and quantities; snapshot() returns a copy.
 * Cohesion: Communicational. addItem(), updateQuantity(), removeItem(), empty() and snapshot() work on the same map
 *   of lines but are independent operations.
 */
/** Cart of the current session: product id to quantity. Prices and stock are always read again from the database. */
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Integer, Integer> items = new LinkedHashMap<>();

    public synchronized void addItem(int productId, int quantity) {
        items.merge(productId, quantity, Integer::sum);
    }

    /** A quantity of 0 removes the product. */
    public synchronized void updateQuantity(int productId, int quantity) {
        if (quantity <= 0) {
            items.remove(productId);
        } else {
            items.put(productId, quantity);
        }
    }

    public synchronized void removeItem(int productId) {
        items.remove(productId);
    }

    public synchronized void empty() {
        items.clear();
    }

    public synchronized Map<Integer, Integer> snapshot() {
        return new LinkedHashMap<>(items);
    }
}
