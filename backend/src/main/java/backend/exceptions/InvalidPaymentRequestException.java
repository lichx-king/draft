package backend.exceptions;

/** The payment request itself is wrong (e.g. a payment id of another order); answered with 400. */
public class InvalidPaymentRequestException extends PaymentException {

    public InvalidPaymentRequestException(String message) {
        super("VALIDATION_ERROR", message);
    }
}
