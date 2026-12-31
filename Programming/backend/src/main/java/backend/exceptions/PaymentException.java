package backend.exceptions;

/*
 * Design Decision (Direct Inheritance Fix instead of Factory / Decorator):
 *   - Rationale: The Lab 12 LSP defect came from InvalidPaymentRequestException extending
 *     PaymentException despite representing a 400 client error rather than a 502 gateway failure.
 *     Making them siblings under AimsException restores subtype substitutability directly without
 *     unnecessary pattern indirection.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - LSP: Conforms (fixed). Strictly represents upstream payment gateway failures (PAYMENT_ERROR, 502);
 *     catching PaymentException no longer accidentally intercepts client validation errors.
 */
/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message to the parent constructor.
 * Cohesion: Functional. Reports one error: the payment gateway failed.
 */
/** A payment gateway (VietQR, PayPal) failed or refused the request (HTTP 502). */
public class PaymentException extends AimsException {

    public PaymentException(String message) {
        super("PAYMENT_ERROR", message);
    }
}
