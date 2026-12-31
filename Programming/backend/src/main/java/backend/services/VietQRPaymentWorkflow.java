package backend.services;

import org.springframework.stereotype.Service;

import backend.dto.PaymentResultDTO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentQRCode;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.subsystems.QRCode;

/*
 * Design Pattern (Template Method - ConcreteClass; Strategy Context):
 *   - Template Method Role: Implements VietQR-specific primitive operations (status polling, returning
 *     PENDING/EXPIRED states without throwing, and exact VND amount verification) within
 *     AbstractPaymentWorkflow.
 *   - Strategy Context: Delegates QR generation and status checks to the active IPaymentQRCode strategy
 *     created by VietQRConfig (Factory).
 */
/*
 * SOLID:
 *   - SRP: Conforms. Encapsulates VietQR QR generation and status-verification hooks while inheriting
 *     shared settlement orchestration from AbstractPaymentWorkflow.
 *   - OCP & DIP: Conforms. Depends exclusively on IOrderSettlementService and IPaymentQRCode interfaces.
 */
/*
 * Coupling:
 *   - IPaymentQRCode: Data coupling. Passes orderCode, invoice total and transfer content.
 *   - IOrderSettlementService: Data/Stamp coupling via AbstractPaymentWorkflow.
 * Cohesion: Functional. Coordinates VietQR gateway operations for UC09.
 */
/** Concrete payment workflow for UC09 (Pay Order by VietQR). */
@Service
public class VietQRPaymentWorkflow extends AbstractPaymentWorkflow<Void> {

    private final IPaymentQRCode paymentQRCode;

    public VietQRPaymentWorkflow(IOrderSettlementService orderSettlement, IPaymentQRCode paymentQRCode) {
        super(orderSettlement);
        this.paymentQRCode = paymentQRCode;
    }

    public boolean isDemo() {
        return paymentQRCode.isDemo();
    }

    public QRCode generateQRCode(String orderCode) {
        Order order = orderSettlement().getRequiredPendingOrder(orderCode);
        return paymentQRCode.generateQRCode(orderCode, order.getInvoice().totalAmount(), "Thanh toan " + orderCode);
    }

    @Override
    protected PaymentStatus queryGateway(Order order, Void request) {
        return paymentQRCode.checkPaymentStatus(order.getOrderCode(), order.getInvoice().totalAmount());
    }

    @Override
    protected PaymentResultDTO handleUnpaidStatus(PaymentStatus status) {
        PaymentState state = status == null ? PaymentState.PENDING : status.state();
        return new PaymentResultDTO(state, null);
    }

    @Override
    protected void verifyPaidAmount(Order order, PaymentStatus status) {
        if (status.amount() != order.getInvoice().totalAmount()) {
            throw new PaymentException("The amount paid (" + status.amount() + " VND) does not match the invoice.");
        }
    }

    @Override
    protected PaymentMethod getPaymentMethod() {
        return PaymentMethod.VIETQR;
    }
}
