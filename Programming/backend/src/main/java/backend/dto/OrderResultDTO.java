package backend.dto;

import java.util.List;

import backend.dto.InvoiceDTO.InvoiceLineDTO;
import backend.entities.order.DeliveryInfo;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;

/*
 * Coupling:
 *   - Order: Stamp coupling. of() reads six attributes (code, status, delivery information, total, items,
 *     creation time) of the Order.
 *   - PaymentTransaction: Stamp coupling for four of its eight fields; Control coupling (mild) because a null
 *     transaction is used as a flag to skip the transaction fields.
 *   - InvoiceDTO.lines(Order): Stamp coupling. Only the lines of the order are needed.
 *   - DeliveryInfo: Data coupling. Five of its six fields are read.
 * Cohesion: Functional. of() builds the single response shown on the order-success screen.
 */
/** Order placed successfully (UI-03g): order and transaction information. */
public record OrderResultDTO(String orderCode, String status, String customerName, String phone, String email,
        String address, String province, int totalAmount, List<InvoiceLineDTO> items, String createdAt,
        String transactionId, String transactionContent, String transactionTime, String paymentMethod) {

    public static OrderResultDTO of(Order order, PaymentTransaction transaction) {
        DeliveryInfo d = order.getDeliveryInfo();
        return new OrderResultDTO(order.getOrderCode(), order.getStatus().name(), d.receiverName(), d.phoneNumber(),
                d.email(), d.shippingAddress(), d.province(), order.getInvoice().totalAmount(), InvoiceDTO.lines(order),
                order.getCreatedAt().toString(),
                transaction == null ? null : transaction.getGatewayTransactionId(),
                transaction == null ? null : transaction.getContent(),
                transaction == null ? null : transaction.getTransactionDatetime().toString(),
                transaction == null ? null : transaction.getMethod().name());
    }
}
