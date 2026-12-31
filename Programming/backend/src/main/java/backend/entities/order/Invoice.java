package backend.entities.order;

/*
 * Coupling:
 *   - No outgoing coupling: only Math is used.
 *   - Order, OrderDAO, InvoiceDTO (users): Data coupling. Invoice.of() takes two int values; OrderDAO creates it
 *     from five int values.
 *   - VAT_RATE is a public constant, not changing data, so it is not common coupling; the frontend repeats the
 *     10% rate.
 * Cohesion: Functional. Invoice.of() computes the VAT and the totals, one task.
 */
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
