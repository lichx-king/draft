package backend.exceptions;

/*
 * Design Decision (Direct Inheritance Fix instead of Factory / Decorator):
 *   - Rationale: Extends AimsException directly as a sibling of PaymentException so 400 client
 *     validation errors are never conflated with 502 upstream gateway outages.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - LSP: Conforms (fixed). Preserves AimsException contract with VALIDATION_ERROR (HTTP 400) without
 *     violating PaymentException's gateway-failure semantics.
 */
/*
 * Coupling:
 *   - AimsException: Data coupling. Passes only an error code and a message.
 * Cohesion: Functional. Reports one error: the payment request does not match the order.
 */
/** The payment request itself is wrong (e.g. a payment id of another order); answered with 400. */
public class InvalidPaymentRequestException extends AimsException {

    public InvalidPaymentRequestException(String message) {
        super("VALIDATION_ERROR", message);
    }
}
