package backend.exceptions;

/** A payment gateway (VietQR, PayPal) failed or refused the request. */
public class PaymentException extends AimsException {

    public PaymentException(String message) {
        super("PAYMENT_ERROR", message);
    }

    protected PaymentException(String code, String message) {
        super(code, message);
    }
}
