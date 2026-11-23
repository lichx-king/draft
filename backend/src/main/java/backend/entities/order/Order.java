package backend.entities.order;

import java.time.LocalDateTime;
import java.util.List;

/** An order: unpaid while it waits in PendingOrderStore, PENDING_PROCESSING once paid and recorded. */
public class Order {

    private int id;
    private final String orderCode;
    private final List<OrderItem> items;
    private final DeliveryInfo deliveryInfo;
    private Invoice invoice;
    private int invoiceId;
    private OrderStatus status = OrderStatus.UNPAID;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Order(String orderCode, List<OrderItem> items, DeliveryInfo deliveryInfo) {
        this.orderCode = orderCode;
        this.items = List.copyOf(items);
        this.deliveryInfo = deliveryInfo;
    }

    public int getSubtotal() {
        return items.stream().mapToInt(OrderItem::getLineTotal).sum();
    }

    public double getTotalWeight() {
        return items.stream().mapToDouble(i -> i.unitWeight() * i.quantity()).sum();
    }

    public Invoice createInvoice(int shippingFee) {
        invoice = Invoice.of(getSubtotal(), shippingFee);
        return invoice;
    }

    public void markPaid() {
        status = OrderStatus.PENDING_PROCESSING;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getOrderCode() { return orderCode; }
    public List<OrderItem> getItems() { return items; }
    public DeliveryInfo getDeliveryInfo() { return deliveryInfo; }
    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice invoice) { this.invoice = invoice; }
    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
