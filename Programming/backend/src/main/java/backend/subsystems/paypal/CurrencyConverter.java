package backend.subsystems.paypal;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * SOLID (SRP Extraction for UC10):
 *   - SRP: Conforms. Isolates VND <-> USD exchange-rate arithmetic and PayPal minimum-charge rounding
 *     from PayPalSubsystem's HTTP/OAuth2 communication.
 */
/*
 * Coupling:
 *   - Pure value calculation using BigDecimal; zero external dependencies.
 * Cohesion: Functional. Converts payment amounts between VND and USD at a configured rate.
 */
/** Converts AIMS VND amounts to 2-decimal USD values for PayPal and back to rounded VND. */
public class CurrencyConverter {

    private static final BigDecimal MIN_USD = new BigDecimal("0.01");

    private final double vndPerUsd;

    public CurrencyConverter(double vndPerUsd) {
        if (vndPerUsd <= 0) {
            throw new IllegalArgumentException("vndPerUsd must be positive.");
        }
        this.vndPerUsd = vndPerUsd;
    }

    public BigDecimal toUsd(int amountVnd) {
        return BigDecimal.valueOf(amountVnd / vndPerUsd).setScale(2, RoundingMode.HALF_UP).max(MIN_USD);
    }

    public int toVnd(String usdText) {
        if (usdText == null || usdText.isBlank()) {
            return 0;
        }
        try {
            return new BigDecimal(usdText.trim())
                    .multiply(BigDecimal.valueOf(vndPerUsd))
                    .setScale(0, RoundingMode.HALF_UP)
                    .intValue();
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
