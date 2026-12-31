package backend.services;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import backend.services.shipping.IShippingFeeStrategy;
import backend.services.shipping.InnerCityShippingStrategy;
import backend.services.shipping.OuterProvinceShippingStrategy;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Context. Normalizes the destination province, selects the first matching
 *     IShippingFeeStrategy (ordered by @Order), and applies the free-shipping discount cap.
 *   - Purpose: Resolves the Lab 12 OCP violation where regional shipping tariffs were hard-coded inside
 *     calculateBaseFee(). New regional tiers register as IShippingFeeStrategy beans without editing this class.
 */
/*
 * SOLID (Lab 12 -> Refactored):
 *   - SRP: Conforms. Coordinates strategy selection and the order-level free-shipping cap.
 *   - OCP & DIP: Conforms (fixed). Depends on the ordered List<IShippingFeeStrategy> abstraction.
 */
/*
 * Coupling:
 *   - IShippingFeeStrategy: Data coupling. Passes normalized province string and totalWeight.
 *   - PlaceOrderController (caller): Data coupling. Passes weight, subtotalExclVAT and province.
 * Cohesion: Functional. Computes the shipping fee for an order.
 */
/**
 * Shipping fee (no VAT): delegates regional base-fee tariffs to IShippingFeeStrategy implementations
 * and applies up to 25,000 VND off when subtotal excl. VAT exceeds 200,000 VND.
 */
@Component
public class ShippingFeeCalculator {

    private static final int FREE_SHIPPING_THRESHOLD = 200_000;
    private static final int MAX_FREE_SHIPPING = 25_000;

    private final List<IShippingFeeStrategy> strategies;

    public ShippingFeeCalculator() {
        this(List.of(new InnerCityShippingStrategy(), new OuterProvinceShippingStrategy()));
    }

    @Autowired
    public ShippingFeeCalculator(List<IShippingFeeStrategy> strategies) {
        if (strategies == null || strategies.isEmpty()) {
            throw new IllegalArgumentException("At least one IShippingFeeStrategy is required.");
        }
        this.strategies = List.copyOf(strategies);
    }

    public record ShippingFee(int shippingFee, boolean freeShippingApplied) {
    }

    public ShippingFee calculate(double totalWeight, int subtotalExclVAT, String province) {
        String normalized = normalizeProvince(province);
        IShippingFeeStrategy strategy = strategies.stream()
                .filter(s -> s.supports(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No shipping strategy matched province: " + province));
        int fee = strategy.calculateBaseFee(totalWeight);
        int discount = subtotalExclVAT > FREE_SHIPPING_THRESHOLD ? Math.min(fee, MAX_FREE_SHIPPING) : 0;
        return new ShippingFee(fee - discount, discount > 0);
    }

    private static String normalizeProvince(String province) {
        if (province == null) {
            return "";
        }
        return Normalizer.normalize(province, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }
}
