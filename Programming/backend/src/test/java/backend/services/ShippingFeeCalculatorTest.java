package backend.services;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import backend.services.ShippingFeeCalculator.ShippingFee;
import backend.services.shipping.IShippingFeeStrategy;
import backend.services.shipping.InnerCityShippingStrategy;
import backend.services.shipping.OuterProvinceShippingStrategy;

class ShippingFeeCalculatorTest {

    private final ShippingFeeCalculator calculator = new ShippingFeeCalculator();

    @Test
    @DisplayName("UT060 Ha Noi, 3.0kg, items 100,000 returns base fee 22,500")
    void hanoiAtBaseWeightLimit() {
        ShippingFee result = calculator.calculate(3.0, 100_000, "Ha Noi");
        assertEquals(22_500, result.shippingFee());
        assertFalse(result.freeShippingApplied());
    }

    @Test
    @DisplayName("UT061 Ha Noi, 3.5kg, items 100,000 adds one 0.5kg step (26,000)")
    void hanoiOneStepOverBaseWeight() {
        ShippingFee result = calculator.calculate(3.5, 100_000, "Ha Noi");
        assertEquals(26_000, result.shippingFee());
        assertFalse(result.freeShippingApplied());
    }

    @Test
    @DisplayName("UT062 Other province, 1.5kg, items 100,000 returns base fee 40,000")
    void otherProvinceAtBaseWeightLimit() {
        ShippingFee result = calculator.calculate(1.5, 100_000, "Da Nang");
        assertEquals(40_000, result.shippingFee());
        assertFalse(result.freeShippingApplied());
    }

    @Test
    @DisplayName("UT063 Other province, 1.5kg, items 250,000 gets max 25,000 discount (15,000)")
    void freeShippingDiscountIsCappedAt25000() {
        ShippingFee result = calculator.calculate(1.5, 250_000, "Da Nang");
        assertEquals(15_000, result.shippingFee());
        assertTrue(result.freeShippingApplied());
    }

    @Test
    @DisplayName("UT064 Ha Noi, 3.0kg, items exactly 200,000 gets no free shipping (22,500)")
    void itemsExactlyAtThresholdGetNoDiscount() {
        ShippingFee result = calculator.calculate(3.0, 200_000, "Ha Noi");
        assertEquals(22_500, result.shippingFee());
        assertFalse(result.freeShippingApplied());
    }

    @Test
    @DisplayName("UT065 Ha Noi, 3.0kg, items 200,001 gets full discount (0)")
    void itemsJustAboveThresholdGetFullDiscount() {
        ShippingFee result = calculator.calculate(3.0, 200_001, "Ha Noi");
        assertEquals(0, result.shippingFee());
        assertTrue(result.freeShippingApplied());
    }

    @Test
    @DisplayName("UT066 Ho Chi Minh City, 5.0kg, items 100,000 adds four 0.5kg steps (36,500)")
    void hoChiMinhCityMultipleExtraSteps() {
        ShippingFee result = calculator.calculate(5.0, 100_000, "Ho Chi Minh City");
        assertEquals(36_500, result.shippingFee());
        assertFalse(result.freeShippingApplied());
    }

    @Test
    @DisplayName("UT067 Ha Noi, 3.2kg, items 100,000 rounds partial step up (26,000)")
    void partialStepIsRoundedUp() {
        ShippingFee result = calculator.calculate(3.2, 100_000, "Ha Noi");
        assertEquals(26_000, result.shippingFee());
        assertFalse(result.freeShippingApplied());
    }

    @Test
    @DisplayName("Strategy OCP: custom regional IShippingFeeStrategy extends calculator without modifying it")
    void customRegionalStrategyIsSelectedWithoutEditingCalculator() {
        IShippingFeeStrategy islandZone = new IShippingFeeStrategy() {
            @Override
            public boolean supports(String normalizedProvince) {
                return normalizedProvince.contains("phu quoc");
            }

            @Override
            public int calculateBaseFee(double totalWeight) {
                return 60_000;
            }
        };
        ShippingFeeCalculator extended = new ShippingFeeCalculator(
                List.of(islandZone, new InnerCityShippingStrategy(), new OuterProvinceShippingStrategy()));

        assertEquals(60_000, extended.calculate(1.0, 100_000, "Phú Quốc").shippingFee());
        assertEquals(35_000, extended.calculate(1.0, 250_000, "Phú Quốc").shippingFee());
    }
}