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
    public boolean isDemo() {
        return true;
    }
}
