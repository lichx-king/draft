package backend.services.shipping;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: ConcreteStrategy for inner-city deliveries (Ha Noi and Ho Chi Minh City).
 *   - Rule: 22,500 VND for the first 3.0 kg, plus 3,500 VND per additional 0.5 kg.
 */
/*
 * SOLID:
 *   - SRP & OCP: Conforms. Isolates the inner-city tariff rule.
 */
@Component
@Order(1)
public class InnerCityShippingStrategy implements IShippingFeeStrategy {

    private static final int BASE_FEE = 22_500;
    private static final double BASE_WEIGHT = 3.0;
    private static final int EXTRA_FEE = 3_500;
    private static final double EXTRA_STEP = 0.5;

    @Override
    public boolean supports(String normalizedProvince) {
        return normalizedProvince.contains("ha noi")
                || normalizedProvince.contains("ho chi minh")
                || normalizedProvince.contains("hcm");
    }

    @Override
    public int calculateBaseFee(double totalWeight) {
        return IShippingFeeStrategy.tieredWeightFee(totalWeight, BASE_FEE, BASE_WEIGHT, EXTRA_FEE, EXTRA_STEP);
    }
}
