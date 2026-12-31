package backend.subsystems;

/*
 * Design Pattern (Strategy Role Segregation - supporting GoF Strategy):
 *   - Role: Optional simulation capability segregated from the production IPaymentQRCode strategy.
 *   - Purpose: Allows VietQRDemoController to trigger simulated transfers without downcasting
 *     IPaymentQRCode via instanceof DemoVietQRSubsystem, keeping production strategies free of demo hooks.
 */
/*
 * SOLID:
 *   - ISP: Conforms. Production QR gateways implement only IPaymentQRCode and are not forced to expose
 *     simulation methods.
 *   - OCP & DIP: Conforms. Any sandbox/mock QR gateway can implement this interface without changing
 *     controllers.
 */
/*
 * Coupling:
 *   - Callers pass only orderCode (Data coupling).
 * Cohesion: Functional. Single operation to simulate a customer bank transfer in non-live modes.
 */
/** Simulation capability implemented only by demo or sandbox QR payment strategies. */
public interface IPaymentQRSimulator {

    /** Marks the issued QR code of the given order as paid, or throws PaymentException if invalid/expired. */
    void markPaid(String orderCode);
}
