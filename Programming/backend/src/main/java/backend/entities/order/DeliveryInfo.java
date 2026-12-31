package backend.entities.order;

/*
 * Coupling:
 *   - No outgoing coupling.
 *   - DeliveryInfoRequest, OrderDAO, OrderResultDTO, InvoiceDTO, EmailService (users): Data coupling. They create
 *     it from simple values or read it field by field; the field note is never filled.
 * Cohesion: Functional. A record holding one concept, the delivery information of an order.
 */
public record DeliveryInfo(String receiverName, String phoneNumber, String email, String province,
        String shippingAddress, String note) {
}
