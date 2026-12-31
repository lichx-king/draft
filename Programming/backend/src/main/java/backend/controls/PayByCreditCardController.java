package backend.controls;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.PaymentResultDTO;
import backend.services.PayPalPaymentWorkflow;
import backend.subsystems.PaymentApproval;
import jakarta.servlet.http.HttpSession;

/*
 * Design Pattern (Template Method & Adapter Client):
 *   - Role: Thin REST controller delegating PayPal payment creation and capture settlement to
 *     PayPalPaymentWorkflow (ConcreteClass of AbstractPaymentWorkflow, backed by IPaymentCreditCard).
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms (fixed). Handles only HTTP request/response binding and return/cancel URL assembly;
 *     duplicated settlement orchestration moved to AbstractPaymentWorkflow / OrderSettlementService.
 *   - OCP: Conforms. Works with any IPaymentCreditCard adapter/strategy configured in PayPalConfig.
 *   - ISP & DIP: Conforms (fixed). No longer depends on PlaceOrderController or nested types of
 *     PayOrderController.
 */
/*
 * Coupling:
 *   - PayPalPaymentWorkflow: Data/Stamp coupling. Passes orderCode, return/cancel URLs, paymentId and
 *     HttpSession.
 *   - PaymentResultDTO, PaymentApproval: Data/Stamp coupling.
 * Cohesion: Functional. Exposes the UC10 credit-card / PayPal endpoints.
 */
/** UC10 Pay order by credit card through PayPal: thin HTTP adapter over PayPalPaymentWorkflow. */
@RestController
public class PayByCreditCardController {

    private final PayPalPaymentWorkflow paymentWorkflow;
    private final String frontendUrl;

    public PayByCreditCardController(PayPalPaymentWorkflow paymentWorkflow,
            @Value("${aims.frontend-url}") String frontendUrl) {
        this.paymentWorkflow = paymentWorkflow;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
    }

    public record PaymentApprovalDTO(String paymentId, String approvalUrl, boolean demo) {
    }

    public record CaptureRequest(String paymentId) {
    }

    @GetMapping("/api/payments/paypal/config")
    public Map<String, Boolean> config() {
        return Map.of("demo", paymentWorkflow.isDemo());
    }

    @PostMapping("/api/payments/paypal/{orderCode}/create")
    public PaymentApprovalDTO createPayment(@PathVariable String orderCode) {
        String page = frontendUrl + "/payment/" + orderCode + "/credit-card";
        PaymentApproval approval = paymentWorkflow.createPayment(
                orderCode, page + "?paypal=return", page + "?paypal=cancel");
        return new PaymentApprovalDTO(approval.paymentId(), approval.approvalUrl(), paymentWorkflow.isDemo());
    }

    @PostMapping("/api/payments/paypal/{orderCode}/capture")
    public PaymentResultDTO capturePayment(@PathVariable String orderCode,
            @RequestBody CaptureRequest request, HttpSession session) {
        return paymentWorkflow.settle(orderCode, request.paymentId(), session);
    }
}
