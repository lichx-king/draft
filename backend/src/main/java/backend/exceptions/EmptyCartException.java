package backend.exceptions;

public class EmptyCartException extends AimsException {

    public EmptyCartException() {
        super("EMPTY_CART", "Your cart is empty.");
    }
}
