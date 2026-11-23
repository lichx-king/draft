package backend.services;

import java.text.Normalizer;
import java.util.Locale;

import org.springframework.stereotype.Component;

/**
 * Shipping fee (no VAT): Ha Noi and Ho Chi Minh City 22,500 VND for the first 3 kg, elsewhere
 * 40,000 VND for the first 1.5 kg, then 3,500 VND per further 0.5 kg. Items over 200,000 VND
 * excl. VAT get up to 25,000 VND off.
 */
@Component
public class ShippingFeeCalculator {

    private static final int INNER_BASE_FEE = 22_500;
    private static final double INNER_BASE_WEIGHT = 3.0;
    private static final int OUTER_BASE_FEE = 40_000;
    private static final double OUTER_BASE_WEIGHT = 1.5;
    private static final int EXTRA_FEE = 3_500;
    private static final double EXTRA_STEP = 0.5;
    private static final int FREE_SHIPPING_THRESHOLD = 200_000;
    private static final int MAX_FREE_SHIPPING = 25_000;

    public record ShippingFee(int shippingFee, boolean freeShippingApplied) {
    }

    public ShippingFee calculate(double totalWeight, int subtotalExclVAT, String province) {
        int fee = calculateBaseFee(totalWeight, province);
        int discount = subtotalExclVAT > FREE_SHIPPING_THRESHOLD ? Math.min(fee, MAX_FREE_SHIPPING) : 0;
        return new ShippingFee(fee - discount, discount > 0);
    }

    private int calculateBaseFee(double totalWeight, String province) {
        boolean inner = isInnerCity(province);
        double baseWeight = inner ? INNER_BASE_WEIGHT : OUTER_BASE_WEIGHT;
        int fee = inner ? INNER_BASE_FEE : OUTER_BASE_FEE;
        if (totalWeight > baseWeight) {
            fee += (int) Math.ceil((totalWeight - baseWeight) / EXTRA_STEP - 1e-9) * EXTRA_FEE;
        }
        return fee;
    }

    private static boolean isInnerCity(String province) {
        if (province == null) {
            return false;
        }
        String s = Normalizer.normalize(province, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
        return s.contains("ha noi") || s.contains("ho chi minh") || s.contains("hcm");
    }
}
