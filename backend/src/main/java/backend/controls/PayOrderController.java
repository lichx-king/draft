package backend.controls;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.OrderResultDTO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentQRCode;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.subsystems.QRCode;
import backend.subsystems.vietqr.DemoVietQRSubsystem;
import jakarta.servlet.http.HttpSession;

/**
 * UC09 Pay order by VietQR. The payment screen asks for a QR code, then polls the status; once the
 * gateway reports PAID the order is recorded through PlaceOrderController.
 */
@RestController
public class PayOrderController {

    private final IPaymentQRCode paymentQRCode;
    private final PlaceOrderController placeOrderController;

    public PayOrderController(IPaymentQRCode paymentQRCode, PlaceOrderController placeOrderController) {
        this.paymentQRCode = paymentQRCode;
        this.placeOrderController = placeOrderController;
    }

    public record QRCodeDTO(String orderCode, int amount, String content, String qrData, String qrLink,
            LocalDateTime expiresAt, boolean demo) {
    }

    /** state PENDING, PAID or EXPIRED; order is set once PAID. */
    public record PaymentResultDTO(PaymentState state, OrderResultDTO order) {
    }

    @PostMapping("/api/payments/vietqr/{orderCode}/qrcode")
    public QRCodeDTO generateQRCode(@PathVariable String orderCode) {
        Order order = placeOrderController.findPendingOrder(orderCode);
        QRCode qr = paymentQRCode.generateQRCode(orderCode, order.getInvoice().totalAmount(), buildContent(orderCode));
        return new QRCodeDTO(qr.orderCode(), qr.amount(), qr.content(), qr.qrData(), qr.qrLink(), qr.expiresAt(),
                paymentQRCode.isDemo());
    }

    @GetMapping("/api/payments/vietqr/{orderCode}/status")
    public synchronized PaymentResultDTO checkPaymentStatus(@PathVariable String orderCode, HttpSession session) {
        Order order;
        try {
            order = placeOrderController.findPendingOrder(orderCode);
        } catch (RuntimeException notPending) {
            // Already recorded by an earlier poll: answer the saved result.
            return new PaymentResultDTO(PaymentState.PAID, placeOrderController.getOrderResult(orderCode));
        }
        PaymentStatus status = paymentQRCode.checkPaymentStatus(orderCode, order.getInvoice().totalAmount());
        if (status.state() != PaymentState.PAID) {
            return new PaymentResultDTO(status.state(), null);
        }
        if (status.amount() != order.getInvoice().totalAmount()) {
            throw new PaymentException("The amount paid (" + status.amount() + " VND) does not match the invoice.");
        }
        PaymentTransaction transaction = new PaymentTransaction(PaymentMethod.VIETQR, status.amount(), status.content());
        transaction.markSuccess(status.transactionId(), status.paidAt());
        OrderResultDTO result = placeOrderController.recordOrder(order, transaction);
        placeOrderController.emptyCart(session);
        return new PaymentResultDTO(PaymentState.PAID, result);
    }

    /** Demo gateway only: stands for the customer's bank transfer. */
    @PostMapping("/api/payments/vietqr/{orderCode}/demo-pay")
    public void demoPay(@PathVariable String orderCode) {
        if (!(paymentQRCode instanceof DemoVietQRSubsystem demo)) {
            throw new PaymentException("Simulated payments are only available with the demo gateway.");
        }
        demo.markPaid(orderCode);
    }

    /** Transfer content the customer sees in the banking app. */
    private String buildContent(String orderCode) {
        return "Thanh toan " + orderCode;
    }
}
