package backend.subsystems;

import java.time.LocalDateTime;

/*
 * Coupling:
 *   - No dependency on other AIMS classes.
 * Cohesion: Functional. Holds the state of one payment and the factory of(state).
 */
public record PaymentStatus(PaymentState state, String transactionId, int amount, String content, LocalDateTime paidAt) {

    public enum PaymentState { PENDING, PAID, EXPIRED, REFUNDED }

    public static PaymentStatus of(PaymentState state) {
        return new PaymentStatus(state, null, 0, null, null);
    }
}
