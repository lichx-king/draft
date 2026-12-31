package backend.controls;

import java.util.Optional;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentQRSimulator;

/*
 * Design Pattern (Segregated Simulator Client supporting GoF Strategy):
 *   - Role: Isolates demo transfer simulation from production payment endpoints in PayOrderController
 *     and interacts only with the optional IPaymentQRSimulator abstraction.
 *   - Purpose: Eliminates Content Coupling (instanceof DemoVietQRSubsystem) and ensures simulation
 *     tooling automatically disables itself when a live VietQR strategy is active.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Serves only the demo bank-transfer simulation endpoint.
 *   - OCP & DIP: Conforms. Depends on Optional<IPaymentQRSimulator>, never on DemoVietQRSubsystem.
 */
/*
 * Coupling:
 *   - IPaymentQRSimulator: Data coupling. Passes only orderCode to markPaid().
 *   - PaymentException: Data coupling. Passes a refusal message when no simulator is active.
 * Cohesion: Functional. Single operation to simulate a VietQR transfer in demo mode.
 */
/** Demo-only endpoint standing in for a customer's bank transfer when a QR simulator bean is active. */
@RestController
public class VietQRDemoController {

    private final Optional<IPaymentQRSimulator> simulator;

    public VietQRDemoController(Optional<IPaymentQRSimulator> simulator) {
        this.simulator = simulator;
    }

    @PostMapping("/api/payments/vietqr/{orderCode}/demo-pay")
    public void demoPay(@PathVariable String orderCode) {
        IPaymentQRSimulator activeSimulator = simulator.orElseThrow(
                () -> new PaymentException("Simulated payments are only available with the demo gateway."));
        activeSimulator.markPaid(orderCode);
    }
}
