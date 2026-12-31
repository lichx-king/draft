package backend.services;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/*
 * Design Pattern (Observer - GoF Behavioral):
 *   - Role: ConcreteObserver listening to OrderSettledEvent from the Subject (OrderSettlementService).
 *   - Purpose: Executes invoice email notification strictly in TransactionPhase.AFTER_COMMIT so that
 *     customers never receive confirmation emails for rolled-back database transactions, and email
 *     failures cannot abort an already committed payment.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Bridges the settled-order event to EmailService only.
 *   - OCP: Conforms. Additional post-payment actions (e.g. loyalty points, audit webhooks) can be added
 *     as sibling observer components without editing OrderSettlementService or this class.
 */
/*
 * Coupling:
 *   - OrderSettledEvent: Stamp coupling. Reads the settled order and transaction from the event.
 *   - EmailService: Stamp coupling. Forwards the order and transaction to sendInvoiceEmail().
 * Cohesion: Functional. Handles a single post-commit notification reaction.
 */
/** Sends the customer invoice email after the order-settlement transaction commits. */
@Component
public class InvoiceEmailObserver {

    private final EmailService emailService;

    public InvoiceEmailObserver(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Observer callback bound to AFTER_COMMIT; fallbackExecution=true keeps unit tests without an
     * active Spring transaction deterministic.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onOrderSettled(OrderSettledEvent event) {
        emailService.sendInvoiceEmail(event.order(), event.transaction());
    }
}
