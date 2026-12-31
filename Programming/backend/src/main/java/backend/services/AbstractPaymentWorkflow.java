package backend.services;

import java.util.Optional;

import backend.dto.OrderResultDTO;
import backend.dto.PaymentResultDTO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import jakarta.servlet.http.HttpSession;

/*
 * Design Pattern (Template Method - GoF Behavioral, Class Scope):
 *   - Role: AbstractClass defining the invariant payment-settlement skeleton in settle() (pending-order
 *     idempotency check -> gateway-specific request validation -> gateway query/capture -> unpaid-state
 *     handling -> amount verification -> PaymentTransaction creation -> atomic order settlement ->
 *     post-settlement cleanup hook).
 *   - Purpose: Eliminates duplicated settlement orchestration across UC09 (VietQRPaymentWorkflow) and
 *     UC10 (PayPalPaymentWorkflow) while letting each concrete workflow customize only its gateway steps.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Encapsulates the invariant payment verification and order-settlement sequence.
 *   - OCP: Conforms. Adding a new payment workflow requires subclassing and implementing the primitive
 *     operations without modifying the final settle() template method.
 *   - ISP & DIP: Conforms. Depends on the narrow IOrderSettlementService abstraction rather than
 *     concrete PlaceOrderController.
 */
/*
 * Coupling:
 *   - IOrderSettlementService: Data coupling for order lookups; Stamp coupling for settleOrder().
 *   - Order, PaymentStatus, PaymentTransaction, PaymentResultDTO: Stamp/Data coupling.
 * Cohesion: Sequential. Each step of settle() feeds its verified state directly into the next step.
 */
/**
 * Template Method skeleton shared by payment workflows (VietQR polling and PayPal capture).
 *
 * @param <R> gateway-specific verification input (e.g. PayPal paymentId String, or Void for VietQR)
 */
public abstract class AbstractPaymentWorkflow<R> {

    private final IOrderSettlementService orderSettlement;

    protected AbstractPaymentWorkflow(IOrderSettlementService orderSettlement) {
        this.orderSettlement = orderSettlement;
    }

    protected final IOrderSettlementService orderSettlement() {
        return orderSettlement;
    }

    /**
     * Template Method: locks the invariant settlement sequence across all payment gateways.
     */
    public final synchronized PaymentResultDTO settle(String orderCode, R request, HttpSession session) {
        Optional<Order> pending = orderSettlement.findPendingOrder(orderCode);
        if (pending.isEmpty()) {
            return new PaymentResultDTO(PaymentState.PAID, orderSettlement.getSettledOrderResult(orderCode));
        }
        Order order = pending.get();

        validateRequest(order, request);

        PaymentStatus status = queryGateway(order, request);
        if (status == null || status.state() != PaymentState.PAID) {
            return handleUnpaidStatus(status);
        }

        verifyPaidAmount(order, status);

        int amount = order.getInvoice().totalAmount();
        PaymentTransaction transaction = new PaymentTransaction(getPaymentMethod(), amount, status.content());
        transaction.markSuccess(status.transactionId(), status.paidAt());
        OrderResultDTO result = orderSettlement.settleOrder(order, transaction, session);
        onPaymentCompleted(orderCode);
        return new PaymentResultDTO(PaymentState.PAID, result);
    }

    /** Hook: validates gateway-specific request arguments before calling the external gateway. */
    protected void validateRequest(Order order, R request) {
    }

    /** Primitive operation: queries or captures payment status from the concrete gateway strategy/adapter. */
    protected abstract PaymentStatus queryGateway(Order order, R request);

    /** Primitive operation: handles a non-PAID gateway response (e.g. return PENDING/EXPIRED or throw). */
    protected abstract PaymentResultDTO handleUnpaidStatus(PaymentStatus status);

    /** Hook: validates the paid amount reported by the gateway when applicable. */
    protected void verifyPaidAmount(Order order, PaymentStatus status) {
    }

    /** Primitive operation: identifies the payment method stored on PaymentTransaction. */
    protected abstract PaymentMethod getPaymentMethod();

    /** Hook: cleans up workflow-specific temporary state after the order is settled. */
    protected void onPaymentCompleted(String orderCode) {
    }
}
