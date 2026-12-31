package backend.services.shipping;

/*
 * Design Pattern (Strategy - GoF Behavioral):
 *   - Role: Strategy interface encapsulating regional base-shipping-fee formulas by destination area.
 *   - Purpose: Replaces hard-coded inner-city vs. outer-province branching inside ShippingFeeCalculator
 *     so new regional shipping tiers (e.g. island/express zones) can be added as @Component beans
 *     without editing ShippingFeeCalculator (OCP).
 */
/*
 * SOLID:
 *   - SRP & OCP: Conforms. Each implementation encapsulates one area's matching rule and weight formula.
 */
/*
 * Coupling:
 *   - Pure primitive/String parameters (Data coupling).
 * Cohesion: Functional. Matches a normalized province string and computes its base shipping fee.
 */
/** Regional base-shipping-fee calculation strategy (UC08). */
public interface IShippingFeeStrategy {

    /** True when this regional tier applies to the given normalized (ASCII lower-case) province name. */
    boolean supports(String normalizedProvince);

    /** Base shipping fee in VND (excluding VAT and free-shipping discount) for the given weight in kg. */
    int calculateBaseFee(double totalWeight);

    static int tieredWeightFee(double totalWeight, int baseFee, double baseWeight, int extraFee, double extraStep) {
        int fee = baseFee;
        if (totalWeight > baseWeight) {
            fee += (int) Math.ceil((totalWeight - baseWeight) / extraStep - 1e-9) * extraFee;
        }
        return fee;
    }
}
