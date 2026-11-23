package backend.subsystems;

/** Credit card payment gateway used by PayByCreditCardController (Lab 07, PayPal subsystem). */
public interface IPaymentCreditCard {

    /**
     * Creates a payment for the order. With a real gateway the customer opens approvalUrl, enters
     * the card there and comes back to returnUrl; the demo gateway answers no approvalUrl.
     */
    PaymentApproval createPayment(String orderCode, int amountVnd, String returnUrl, String cancelUrl);

    /** Takes the money of an approved payment; the answer is PAID with the gateway transaction. */
    PaymentStatus capturePayment(String paymentId);

    default boolean isDemo() {
        return false;
    }
}
