package backend.subsystems.vietqr;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * Design Pattern (Simple Factory - creational idiom, not a GoF pattern; supplies the active GoF Strategy):
 *   - Role: Creation method creating and wiring the active VietQR gateway strategy from
 *     externalized properties (aims.vietqr.mode), mirroring PayPalConfig.
 *   - Purpose: Removes @Component from DemoVietQRSubsystem so adding or activating a production
 *     VietQRSubsystem adapter/strategy bean (with havingValue = "live") requires zero edits to existing
 *     strategy or controller classes.
 *   - Limitation: No live gateway exists yet. With VIETQR_MODE=live no IPaymentQRCode bean is created and
 *     the application does not start until that bean is added here.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Solely responsible for selecting and constructing VietQR gateway beans.
 *   - OCP & DIP: Conforms. Consumers inject IPaymentQRCode or Optional<IPaymentQRSimulator>; a live
 *     gateway needs one new class and one bean method here, and no change in the consumers.
 */
/*
 * Coupling:
 *   - DemoVietQRSubsystem: Data coupling. Instantiates the demo strategy when aims.vietqr.mode=demo.
 * Cohesion: Functional. Single factory responsibility for the VietQR subsystem.
 */
/** Factory configuration creating the active VietQR payment strategy based on aims.vietqr.mode. */
@Configuration
public class VietQRConfig {

    /** Factory method producing the demo QR payment strategy when aims.vietqr.mode=demo (default). */
    @Bean
    @ConditionalOnProperty(name = "aims.vietqr.mode", havingValue = "demo", matchIfMissing = true)
    public DemoVietQRSubsystem demoVietQRSubsystem(
            @Value("${aims.vietqr.demo.bank-bin:970422}") String bankBin,
            @Value("${aims.vietqr.demo.account-number:0000000000}") String accountNumber) {
        LoggerFactory.getLogger(VietQRConfig.class).info("VietQR mode is demo: registering DemoVietQRSubsystem");
        return new DemoVietQRSubsystem(bankBin, accountNumber);
    }
}
