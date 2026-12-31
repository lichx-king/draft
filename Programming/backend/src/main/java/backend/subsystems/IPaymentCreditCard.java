package backend.subsystems;

/*
 * Design Pattern (Adapter Target & Strategy Interface - GoF Structural / Behavioral):
 *   - Role: Target domain interface that shields AIMS from third-party credit-card/PayPal REST APIs,
 *     OAuth2 tokens and USD currency formatting.
 *   - Purpose: Lets PayPalPaymentWorkflow treat PayPalSubsystem (Adapter over PayPal Orders v2 HTTP API)
 *     and DemoPayPalSubsystem identically, selected at startup by PayPalConfig (Factory).
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - OCP & DIP: Conforms. New card payment gateways implement this interface without changing
 *     PayPalPaymentWorkflow or PayByCreditCardController.
 *   - LSP: Conforms (fixed). Contract now explicitly specifies that capturePayment() returns
 *     PaymentStatus.amount in VND (rounded equivalent when captured in foreign currency).
 *   - ISP: Conforms. Clients use every operation of this narrow 3-method interface.
 */
/*
 * Coupling:
 *   - PaymentApproval, PaymentStatus: Stamp coupling. Returns typed gateway value records.
 * Cohesion: Functional. Declares the operations of a credit-card payment gateway.
 */
/** Credit card payment gateway target interface (Lab 07, PayPal subsystem). */
public interface IPaymentCreditCard {

    /**
     * Creates a payment for the order priced in VND. Real gateways return an approvalUrl where the
     * customer enters card details; demo gateways return a null approvalUrl.
     */
    PaymentApproval createPayment(String orderCode, int amountVnd, String returnUrl, String cancelUrl);

    /**
     * Captures an approved payment; returns PAID with the gateway transaction ID and the captured
     * amount expressed in VND.
     */
    PaymentStatus capturePayment(String paymentId);

    /**
     * Refunds a captured payment (full or partial, priced in VND); returns REFUNDED with the
     * gateway refund ID and refunded amount expressed in VND.
     */
    default PaymentStatus refund(String captureId, int amountVnd) {
        throw new backend.exceptions.PaymentException("Refund is not supported by this payment gateway.");
    }

    default boolean isDemo() {
        return false;
    }
}
