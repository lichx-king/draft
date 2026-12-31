package backend.services;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import backend.dto.PaymentResultDTO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.exceptions.InvalidPaymentRequestException;
import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentCreditCard;
import backend.subsystems.PaymentApproval;
import backend.subsystems.PaymentStatus;

/*
 * Design Pattern (Template Method - ConcreteClass; Strategy/Adapter Context):
 *   - Template Method Role: Implements PayPal-specific primitive operations (paymentId ownership check,
 *     capturePayment() execution, failure on non-PAID capture, and temporary paymentId cleanup) within
 *     AbstractPaymentWorkflow.
 *   - Adapter/Strategy Context: Delegates gateway operations to IPaymentCreditCard without knowing
 *     whether PayPalSubsystem (Adapter) or DemoPayPalSubsystem is active.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Manages PayPal payment creation and capture steps without duplicating order
 *     settlement or HTTP routing concerns.
 *   - OCP & DIP: Conforms. Extends AbstractPaymentWorkflow and injects IOrderSettlementService and
 *     IPaymentCreditCard abstractions.
 */
/*
 * Coupling:
 *   - IPaymentCreditCard: Data coupling. Passes orderCode, amount and URLs or paymentId.
 *   - IOrderSettlementService: Data/Stamp coupling via AbstractPaymentWorkflow.
 * Cohesion: Sequential. createPayment() records the order's paymentId verified during settle().
 */
/** Concrete payment workflow for UC10 (Pay Order by Credit Card / PayPal). */
@Service
public class PayPalPaymentWorkflow extends AbstractPaymentWorkflow<String> {

    private final IPaymentCreditCard paymentCreditCard;
    /** Payment created for each order code, so a capture cannot pay another order. */
    private final Map<String, String> paymentIds = new ConcurrentHashMap<>();

    public PayPalPaymentWorkflow(IOrderSettlementService orderSettlement, IPaymentCreditCard paymentCreditCard) {
        super(orderSettlement);
        this.paymentCreditCard = paymentCreditCard;
    }

    public boolean isDemo() {
        return paymentCreditCard.isDemo();
    }

    public PaymentApproval createPayment(String orderCode, String returnUrl, String cancelUrl) {
        Order order = orderSettlement().getRequiredPendingOrder(orderCode);
        PaymentApproval approval = paymentCreditCard.createPayment(
                orderCode, order.getInvoice().totalAmount(), returnUrl, cancelUrl);
        paymentIds.put(orderCode, approval.paymentId());
        return approval;
    }

    @Override
    protected void validateRequest(Order order, String paymentId) {
        if (paymentId == null || !paymentId.equals(paymentIds.get(order.getOrderCode()))) {
            throw new InvalidPaymentRequestException(
                    "This payment does not belong to order " + order.getOrderCode() + ".");
        }
    }

    @Override
    protected PaymentStatus queryGateway(Order order, String paymentId) {
        return paymentCreditCard.capturePayment(paymentId);
    }

    @Override
    protected PaymentResultDTO handleUnpaidStatus(PaymentStatus status) {
        throw new PaymentException("PayPal did not complete the payment. Please try again.");
    }

    @Override
    protected PaymentMethod getPaymentMethod() {
        return PaymentMethod.PAYPAL;
    }

    @Override
    protected void onPaymentCompleted(String orderCode) {
        paymentIds.remove(orderCode);
    }
}
