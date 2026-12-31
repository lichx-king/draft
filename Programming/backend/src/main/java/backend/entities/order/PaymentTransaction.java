package backend.entities.order;

import java.time.LocalDateTime;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 *   - PayByCreditCardController, PayOrderController (creators): Data coupling. The constructor and
 *     markSuccess() take simple values.
 *   - PaymentTransactionDAO: Stamp coupling. The DAO reads every field to save the transaction.
 *   - Any class: potential content coupling. setId() is public but no class calls it, so any class
 *     could change the identity of a saved transaction.
 * Cohesion: Functional. Holds the state of one payment and its changes (markSuccess(), markFailed()).
 */
/** A payment through VietQR or PayPal (table PaymentTransaction). */
public class PaymentTransaction {

    public enum PaymentMethod { VIETQR, PAYPAL }

    public enum TransactionStatus { PENDING, SUCCESS, FAILED, CANCELLED }

    private int id;
    private final PaymentMethod method;
    private final int amount;
    private final String content;
    private TransactionStatus status = TransactionStatus.PENDING;
    private String gatewayTransactionId;
    private LocalDateTime transactionDatetime = LocalDateTime.now();
    private String errorMessage;

    public PaymentTransaction(PaymentMethod method, int amount, String content) {
        this.method = method;
        this.amount = amount;
        this.content = content;
    }

    public void markSuccess(String gatewayTransactionId, LocalDateTime time) {
        this.status = TransactionStatus.SUCCESS;
        this.gatewayTransactionId = gatewayTransactionId;
        this.transactionDatetime = time;
    }

    public void markFailed(String errorMessage) {
        this.status = TransactionStatus.FAILED;
        this.errorMessage = errorMessage;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public PaymentMethod getMethod() { return method; }
    public int getAmount() { return amount; }
    public String getContent() { return content; }
    public TransactionStatus getStatus() { return status; }
    public String getGatewayTransactionId() { return gatewayTransactionId; }
    public LocalDateTime getTransactionDatetime() { return transactionDatetime; }
    public String getErrorMessage() { return errorMessage; }
}
