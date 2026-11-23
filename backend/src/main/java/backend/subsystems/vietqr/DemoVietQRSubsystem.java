package backend.subsystems.vietqr;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentQRCode;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.subsystems.QRCode;

/**
 * Stand-in for VietQRSubsystem until the group has a VietQR merchant account (decided for the
 * first version). It issues a QR valid for 15 minutes and reports it paid after markPaid().
 * The real subsystem implements the same interface, so PayOrderController does not change.
 */
@Component
public class DemoVietQRSubsystem implements IPaymentQRCode {

    private static final int VALID_MINUTES = 15;

    private record Issued(QRCode qr, boolean paid, LocalDateTime paidAt) {
    }

    private final Map<String, Issued> issued = new ConcurrentHashMap<>();

    @Override
    public QRCode generateQRCode(String orderCode, int amount, String content) {
        String transactionId = "DEMO" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        QRCode qr = new QRCode(orderCode, amount, content,
                "VIETQR-DEMO|" + orderCode + "|" + amount + "|" + content, null, transactionId,
                LocalDateTime.now().plusMinutes(VALID_MINUTES));
        issued.put(orderCode, new Issued(qr, false, null));
        return qr;
    }

    @Override
    public PaymentStatus checkPaymentStatus(String orderCode, int amount) {
        Issued entry = issued.get(orderCode);
        if (entry == null) {
            throw new PaymentException("No QR code was issued for order " + orderCode + ".");
        }
        QRCode qr = entry.qr();
        if (entry.paid()) {
            return new PaymentStatus(PaymentState.PAID, qr.transactionId(), qr.amount(), qr.content(), entry.paidAt());
        }
        return PaymentStatus.of(LocalDateTime.now().isAfter(qr.expiresAt()) ? PaymentState.EXPIRED : PaymentState.PENDING);
    }

    @Override
    public boolean isDemo() {
        return true;
    }

    /** Simulates the customer's bank transfer. */
    public void markPaid(String orderCode) {
        Issued entry = issued.get(orderCode);
        if (entry == null || LocalDateTime.now().isAfter(entry.qr().expiresAt())) {
            throw new PaymentException("The QR code of order " + orderCode + " does not exist or has expired.");
        }
        issued.put(orderCode, new Issued(entry.qr(), true, LocalDateTime.now()));
    }
}
