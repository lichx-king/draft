package backend.daos;

import java.sql.Timestamp;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import backend.entities.order.PaymentTransaction;
import backend.entities.order.PaymentTransaction.PaymentMethod;

/*
 * SOLID (Lab 12):
 *   - SRP: Conforms. It only stores and reads payments.
 */
/*
 * Coupling:
 *   - PaymentTransaction: Stamp coupling. insertPayment() receives the whole transaction and reads
 *     every field to save it; findSuccessfulPayment() rebuilds it with the constructor and
 *     markSuccess() (data coupling).
 *   - JdbcTemplate: Data coupling. Only an SQL text and its arguments are passed.
 *   - OrderSettlementService (caller): Stamp coupling for insertPayment(PaymentTransaction, int),
 *     Data coupling for findSuccessfulPayment(int).
 * Cohesion: Communicational. insertPayment() and findSuccessfulPayment() work on the same table
 *   PaymentTransaction.
 */
/** Table PaymentTransaction: saves the payment of an invoice and reads its successful payment. */
@Repository
public class PaymentTransactionDAO {

    private final JdbcTemplate jdbcTemplate;

    public PaymentTransactionDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insertPayment(PaymentTransaction t, int invoiceId) {
        jdbcTemplate.update("INSERT INTO PaymentTransaction (invoice_id, method, type, status, amount, "
                + "gatewayTransactionId, content, transactionDatetime, errorMessage) VALUES (?, ?, 'PAYMENT', ?, ?, ?, ?, ?, ?)",
                invoiceId, t.getMethod().name(), t.getStatus().name(), t.getAmount(), t.getGatewayTransactionId(),
                t.getContent(), Timestamp.valueOf(t.getTransactionDatetime()), t.getErrorMessage());
    }

    /** The successful payment of an invoice, if any. */
    public Optional<PaymentTransaction> findSuccessfulPayment(int invoiceId) {
        return jdbcTemplate.query("SELECT method, amount, content, gatewayTransactionId, transactionDatetime "
                + "FROM PaymentTransaction WHERE invoice_id = ? AND type = 'PAYMENT' AND status = 'SUCCESS'",
                (rs, n) -> {
                    PaymentTransaction t = new PaymentTransaction(PaymentMethod.valueOf(rs.getString("method")),
                            rs.getInt("amount"), rs.getString("content"));
                    t.markSuccess(rs.getString("gatewayTransactionId"),
                            rs.getTimestamp("transactionDatetime").toLocalDateTime());
                    return t;
                }, invoiceId).stream().findFirst();
    }
}
