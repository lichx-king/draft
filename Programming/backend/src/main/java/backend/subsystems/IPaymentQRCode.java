package backend.subsystems;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Strategy interface encapsulating interchangeable QR payment gateway algorithms
 *     (e.g. in-memory DemoVietQRSubsystem vs. live VietQR merchant API adapter).
 *   - Purpose: Lets PayOrderController generate QR codes and verify payment status identically
 *     regardless of which gateway strategy is selected by VietQRConfig at runtime.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - OCP & DIP: Conforms. New QR payment providers implement this strategy interface and are wired
 *     via configuration without modifying PayOrderController.
 */
/*
 * Coupling:
 *   - QRCode, PaymentStatus: Stamp coupling. The two operations return whole records.
 * Cohesion: Functional. Declares the core operations of a QR code payment gateway.
 */
/** QR code payment gateway strategy used by PayOrderController (Lab 07, VietQR subsystem). */
public interface IPaymentQRCode {

    QRCode generateQRCode(String orderCode, int amount, String content);

    PaymentStatus checkPaymentStatus(String orderCode, int amount);

    /** True for demo strategies that support simulated transfers alongside standard QR polling. */
    default boolean isDemo() {
        return false;
    }
}
