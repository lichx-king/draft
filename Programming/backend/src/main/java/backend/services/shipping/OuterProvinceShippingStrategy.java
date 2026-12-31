package backend.services.shipping;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: ConcreteStrategy fallback for outer provinces outside Ha Noi and Ho Chi Minh City.
 *   - Rule: 40,000 VND for the first 1.5 kg, plus 3,500 VND per additional 0.5 kg.
 */
/*
 * SOLID:
 *   - SRP & OCP: Conforms. Isolates the outer-province tariff rule; ordered last as the default strategy.
 */
@Component
@Order(100)
public class OuterProvinceShippingStrategy implements IShippingFeeStrategy {

    private static final int BASE_FEE = 40_000;
    private static final double BASE_WEIGHT = 1.5;
    private static final int EXTRA_FEE = 3_500;
    private static final double EXTRA_STEP = 0.5;

    @Override
    public boolean supports(String normalizedProvince) {
        return true;
    }

    @Override
    public int calculateBaseFee(double totalWeight) {
        return IShippingFeeStrategy.tieredWeightFee(totalWeight, BASE_FEE, BASE_WEIGHT, EXTRA_FEE, EXTRA_STEP);
    }
}
