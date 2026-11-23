package backend.exceptions;

public class OrderNotFoundException extends AimsException {

    public OrderNotFoundException(String orderCode) {
        super("NOT_FOUND", "Order " + orderCode + " was not found or has expired. Please place the order again.");
    }
}
