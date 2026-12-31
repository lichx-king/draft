package backend.controls;

import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.PaymentResultDTO;
import backend.services.VietQRPaymentWorkflow;
import backend.subsystems.QRCode;
import jakarta.servlet.http.HttpSession;

/*
 * Design Pattern (Template Method & Strategy Client):
 *   - Role: Thin REST controller delegating QR generation and status settlement to
 *     VietQRPaymentWorkflow (ConcreteClass of AbstractPaymentWorkflow, using IPaymentQRCode Strategy).
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Binds HTTP paths/parameters for UC09 VietQR endpoints only; settlement template
 *     lives in AbstractPaymentWorkflow / VietQRPaymentWorkflow and demo simulation lives in
 *     VietQRDemoController.
 *   - OCP, ISP, DIP: Conforms. No instanceof DemoVietQRSubsystem and no PlaceOrderController dependency.
 */
/*
 * Coupling:
 *   - VietQRPaymentWorkflow: Data/Stamp coupling. Passes orderCode and HttpSession; maps QRCode to DTO.
 *   - PaymentResultDTO: Data/Stamp coupling. Top-level DTO shared with UC10.
 * Cohesion: Functional. Exposes the two production VietQR endpoints of UC09.
 */
/** UC09 Pay order by VietQR: thin HTTP adapter over VietQRPaymentWorkflow. */
@RestController
public class PayOrderController {

    private final VietQRPaymentWorkflow paymentWorkflow;

    public PayOrderController(VietQRPaymentWorkflow paymentWorkflow) {
        this.paymentWorkflow = paymentWorkflow;
    }

    public record QRCodeDTO(String orderCode, int amount, String content, String qrData, String qrLink,
            LocalDateTime expiresAt, boolean demo) {
    }

    @PostMapping("/api/payments/vietqr/{orderCode}/qrcode")
    public QRCodeDTO generateQRCode(@PathVariable String orderCode) {
        QRCode qr = paymentWorkflow.generateQRCode(orderCode);
        return new QRCodeDTO(qr.orderCode(), qr.amount(), qr.content(), qr.qrData(), qr.qrLink(), qr.expiresAt(),
                paymentWorkflow.isDemo());
    }

    @GetMapping("/api/payments/vietqr/{orderCode}/status")
    public PaymentResultDTO checkPaymentStatus(@PathVariable String orderCode, HttpSession session) {
        return paymentWorkflow.settle(orderCode, null, session);
    }
}
