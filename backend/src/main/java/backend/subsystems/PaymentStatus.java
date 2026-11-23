package backend.subsystems;

import java.time.LocalDateTime;

public record PaymentStatus(PaymentState state, String transactionId, int amount, String content, LocalDateTime paidAt) {

    public enum PaymentState { PENDING, PAID, EXPIRED }

    public static PaymentStatus of(PaymentState state) {
        return new PaymentStatus(state, null, 0, null, null);
    }
}
