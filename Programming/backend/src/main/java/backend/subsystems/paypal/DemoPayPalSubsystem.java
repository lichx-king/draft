package backend.subsystems.paypal;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentCreditCard;
import backend.subsystems.PaymentApproval;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;

/*
 * Design Pattern (Strategy / Demo Adapter Implementation):
 *   - Role: In-memory implementation of IPaymentCreditCard selected by PayPalConfig (Factory) when
 *     PayPal sandbox credentials are not configured.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - LSP: Conforms. Returns PaymentStatus.amount in VND, matching the standardized IPaymentCreditCard
 *     postcondition honoured by PayPalSubsystem.
 */
/*
 * Coupling:
 *   - IPaymentCreditCard: Data coupling. Implements the interface without requiring instanceof checks.
 *   - PaymentApproval, PaymentStatus, PaymentException: Data coupling.
 * Cohesion: Functional. Simulates card payment creation and one-time capture in memory.
 */
/** Used when no PayPal keys are set: every created payment can be captured once. */
public class DemoPayPalSubsystem implements IPaymentCreditCard {

    private record Created(String orderCode, int amountVnd) {
    }

    private final Map<String, Created> created = new ConcurrentHashMap<>();

    @Override
    public PaymentApproval createPayment(String orderCode, int amountVnd, String returnUrl, String cancelUrl) {
        String paymentId = "DEMO-PP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        created.put(paymentId, new Created(orderCode, amountVnd));
        return new PaymentApproval(paymentId, null, "CREATED");
    }

    @Override
    public PaymentStatus capturePayment(String paymentId) {
        Created payment = created.remove(paymentId);
        if (payment == null) {
            throw new PaymentException("Payment " + paymentId + " does not exist or was already captured.");
        }
        String captureId = "DEMO-CAP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentStatus(PaymentState.PAID, captureId, payment.amountVnd(),
                "PayPal card payment " + payment.orderCode(), LocalDateTime.now());
    }

    @Override
    public PaymentStatus refund(String captureId, int amountVnd) {
        if (amountVnd <= 0) {
            throw new IllegalArgumentException("Refund amount must be positive.");
        }
        String refundId = "DEMO-REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentStatus(PaymentState.REFUNDED, refundId, amountVnd,
                "Demo PayPal refund for " + captureId, LocalDateTime.now());
    }

    @Override
    public boolean isDemo() {
        return true;
    }
}
