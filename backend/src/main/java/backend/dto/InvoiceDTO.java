package backend.dto;

import java.util.List;

import backend.entities.order.Invoice;
import backend.entities.order.Order;

/** Invoice shown before payment (UI-03b, UI-03d). */
public record InvoiceDTO(String orderCode, List<InvoiceLineDTO> items, int totalExcludingVat, int vatAmount,
        int totalIncludingVat, int shippingFee, int totalAmount, DeliveryInfoRequest delivery) {

    public record InvoiceLineDTO(Integer productId, String title, int unitPrice, int quantity, int lineTotal) {
    }

    static List<InvoiceLineDTO> lines(Order order) {
        return order.getItems().stream().map(i -> new InvoiceLineDTO(i.productId(), i.productTitle(), i.unitPrice(),
                i.quantity(), i.getLineTotal())).toList();
    }

    public static InvoiceDTO fromOrder(Order order) {
        Invoice inv = order.getInvoice();
        return new InvoiceDTO(order.getOrderCode(), lines(order), inv.totalProductPriceExclVAT(), inv.vatAmount(),
                inv.totalProductPriceInclVAT(), inv.shippingFee(), inv.totalAmount(),
                DeliveryInfoRequest.fromEntity(order.getDeliveryInfo()));
    }
}
