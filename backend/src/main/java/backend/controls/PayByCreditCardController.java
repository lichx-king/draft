package backend.controls;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import backend.controls.PayOrderController.PaymentResultDTO;
import backend.dto.OrderResultDTO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.exceptions.InvalidPaymentRequestException;
import backend.subsystems.IPaymentCreditCard;
import backend.subsystems.PaymentApproval;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import jakarta.servlet.http.HttpSession;

/**
 * UC10 Pay order by credit card through PayPal. The card number never reaches AIMS: the demo
 * gateway needs none, and the real one asks for it on PayPal's page.
 */
@RestController
public class PayByCreditCardController {

    private final IPaymentCreditCard paymentCreditCard;
    private final PlaceOrderController placeOrderController;
    private final String frontendUrl;
    /** Payment created for each order code, so a capture cannot pay another order. */
    private final Map<String, String> paymentIds = new ConcurrentHashMap<>();

    public PayByCreditCardController(IPaymentCreditCard paymentCreditCard, PlaceOrderController placeOrderController,
            @Value("${aims.frontend-url}") String frontendUrl) {
        this.paymentCreditCard = paymentCreditCard;
        this.placeOrderController = placeOrderController;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
    }

    public record PaymentApprovalDTO(String paymentId, String approvalUrl, boolean demo) {
    }

    public record CaptureRequest(String paymentId) {
    }

    @GetMapping("/api/payments/paypal/config")
    public Map<String, Boolean> config() {
        return Map.of("demo", paymentCreditCard.isDemo());
    }

    @PostMapping("/api/payments/paypal/{orderCode}/create")
    public PaymentApprovalDTO createPayment(@PathVariable String orderCode) {
        Order order = placeOrderController.findPendingOrder(orderCode);
        String page = frontendUrl + "/payment/" + orderCode + "/credit-card";
        PaymentApproval approval = paymentCreditCard.createPayment(orderCode, order.getInvoice().totalAmount(),
                page + "?paypal=return", page + "?paypal=cancel");
        paymentIds.put(orderCode, approval.paymentId());
        return new PaymentApprovalDTO(approval.paymentId(), approval.approvalUrl(), paymentCreditCard.isDemo());
    }

    @PostMapping("/api/payments/paypal/{orderCode}/capture")
    public synchronized PaymentResultDTO capturePayment(@PathVariable String orderCode,
            @RequestBody CaptureRequest request, HttpSession session) {
        Order order;
        try {
            order = placeOrderController.findPendingOrder(orderCode);
        } catch (RuntimeException notPending) {
            return new PaymentResultDTO(PaymentState.PAID, placeOrderController.getOrderResult(orderCode));
        }
        if (request.paymentId() == null || !request.paymentId().equals(paymentIds.get(orderCode))) {
            throw new InvalidPaymentRequestException("This payment does not belong to order " + orderCode + ".");
        }
        PaymentStatus status = paymentCreditCard.capturePayment(request.paymentId());
        int amount = order.getInvoice().totalAmount();
        PaymentTransaction transaction = new PaymentTransaction(PaymentMethod.PAYPAL, amount, status.content());
        transaction.markSuccess(status.transactionId(), status.paidAt());
        OrderResultDTO result = placeOrderController.recordOrder(order, transaction);
        paymentIds.remove(orderCode);
        placeOrderController.emptyCart(session);
        return new PaymentResultDTO(PaymentState.PAID, result);
    }
}
