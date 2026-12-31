package backend.exceptions;

/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 * Cohesion: Functional. Reports one error: the order does not exist.
 */
public class OrderNotFoundException extends AimsException {

    public OrderNotFoundException(String orderCode) {
        super("NOT_FOUND", "Order " + orderCode + " was not found or has expired. Please place the order again.");
    }
}
