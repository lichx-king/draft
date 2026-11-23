package backend.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import backend.daos.EmailLogDAO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;

/**
 * Customer emails. First version: the email is written to the log and to EmailLog, not sent.
 * A failure never breaks the order.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final EmailLogDAO emailLogDAO;

    public EmailService(EmailLogDAO emailLogDAO) {
        this.emailLogDAO = emailLogDAO;
    }

    public void sendInvoiceEmail(Order order, PaymentTransaction transaction) {
        try {
            log.info("Invoice email to {}: order {}, total {} VND, transaction {} ({})",
                    order.getDeliveryInfo().email(), order.getOrderCode(), order.getInvoice().totalAmount(),
                    transaction.getGatewayTransactionId(), transaction.getContent());
            emailLogDAO.record(order.getId(), "INVOICE", "SENT", null);
        } catch (RuntimeException e) {
            log.warn("Cannot log the invoice email of order {}: {}", order.getOrderCode(), e.getMessage());
        }
    }
}
