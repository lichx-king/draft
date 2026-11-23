package backend.subsystems;

/** QR code payment gateway used by PayOrderController (Lab 07, VietQR subsystem). */
public interface IPaymentQRCode {

    QRCode generateQRCode(String orderCode, int amount, String content);

    PaymentStatus checkPaymentStatus(String orderCode, int amount);

    /** True for the demo gateway, which accepts a simulated payment instead of a real transfer. */
    default boolean isDemo() {
        return false;
    }
}
