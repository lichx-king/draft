package backend.entities.order;

/** Amounts in VND. VAT applies to the products only, not to the shipping fee. */
public record Invoice(int totalProductPriceExclVAT, int vatAmount, int totalProductPriceInclVAT, int shippingFee,
        int totalAmount) {

    public static final double VAT_RATE = 0.10;

    public static Invoice of(int totalExclVAT, int shippingFee) {
        int vat = (int) Math.round(totalExclVAT * VAT_RATE);
        int inclVAT = totalExclVAT + vat;
        return new Invoice(totalExclVAT, vat, inclVAT, shippingFee, inclVAT + shippingFee);
    }
}
