package backend.dto;

import backend.subsystems.PaymentStatus.PaymentState;

/*
 * SOLID (Refactored):
 *   - SRP: Conforms. Pure response carrier shared by payment workflows (UC09 VietQR, UC10 PayPal),
 *     moved out of PayOrderController so UC10 no longer depends on the UC09 controller class.
 */
/*
 * Coupling:
 *   - PaymentState, OrderResultDTO: Stamp/Data coupling. Carries payment state and settled order summary.
 * Cohesion: Functional. Represents the outcome of a payment verification or capture request.
 */
/** Payment status response shared across payment endpoints; order is populated once state is PAID. */
public record PaymentResultDTO(PaymentState state, OrderResultDTO order) {
}
