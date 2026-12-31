package backend.services;

import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;

/*
 * Design Pattern (Observer - GoF Behavioral):
 *   - Role: Event payload published by the Subject (OrderSettlementService) once a paid order and its
 *     payment transaction have been recorded.
 *   - Purpose: Decouples core ACID order/stock persistence from post-settlement side effects such as
 *     sending invoice emails, allowing new observers to subscribe without modifying the settlement flow.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Immutable carrier for one domain event.
 *   - OCP: Conforms. New post-payment listeners consume this event without altering publishers.
 */
/*
 * Coupling:
 *   - Order, PaymentTransaction: Stamp coupling. Carries the settled order and transaction to observers.
 * Cohesion: Functional. Holds the context of a single settled-order event.
 */
/** Domain event emitted when an unpaid order transitions to PAID and is persisted. */
public record OrderSettledEvent(Order order, PaymentTransaction transaction) {
}
