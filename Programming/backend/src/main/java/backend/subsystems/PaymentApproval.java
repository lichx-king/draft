package backend.subsystems;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 * Cohesion: Functional. Holds the answer of one createPayment() call (payment id, approval page,
 *   gateway status).
 */
/** approvalUrl is null when the payment needs no approval page (demo gateway). */
public record PaymentApproval(String paymentId, String approvalUrl, String status) {
}
