package backend.exceptions;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 * Cohesion: Functional. Reports one error: the cart is empty.
 */
public class EmptyCartException extends AimsException {

    public EmptyCartException() {
        super("EMPTY_CART", "Your cart is empty.");
    }
}
