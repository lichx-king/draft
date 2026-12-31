package backend.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import backend.daos.EmailLogDAO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;

/*
 * SOLID (Lab 12):
 *   - DIP: Issue. It depends on the concrete EmailLogDAO; replacing the data access requires
 *     editing it.
 *     Improvement: Inject data access interfaces.
 */
/*
 * Coupling:
 *   - EmailLogDAO: Data coupling. record() takes the order id, the email type, the status and an error message.
 *   - Order, PaymentTransaction: Stamp coupling. sendInvoiceEmail() takes whole objects but uses four Order
 *     attributes (email, code, total, id) and two transaction fields (gateway id, content).
 *   - InvoiceEmailObserver (caller): Stamp coupling (same call).
 *   - SLF4J Logger: Data coupling. A private static logger, not shared data.
 * Cohesion: Functional. The only operation, sendInvoiceEmail(), logs the email and records it. It would become
 *   logical if the approved and rejected emails were added to the same class.
 */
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
