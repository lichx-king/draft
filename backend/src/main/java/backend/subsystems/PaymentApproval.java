package backend.subsystems;

/** approvalUrl is null when the payment needs no approval page (demo gateway). */
public record PaymentApproval(String paymentId, String approvalUrl, String status) {
}
