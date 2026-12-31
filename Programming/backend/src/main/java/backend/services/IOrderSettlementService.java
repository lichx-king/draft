package backend.services;

import java.util.Optional;

import backend.dto.OrderResultDTO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;
import jakarta.servlet.http.HttpSession;

/*
 * SOLID Refactoring (Narrow Service Interface - ISP & DIP):
 *   - Role: Narrow service contract decoupling payment controllers from PlaceOrderController and
 *     low-level persistence classes (PendingOrderStore, OrderDAO, PaymentTransactionDAO, ProductDAO).
 *   - Note: Kept as a plain service abstraction rather than forcing an extra GoF pattern; its
 *     implementation participates in the Observer Pattern as the Subject publishing OrderSettledEvent.
 */
/*
 * SOLID:
 *   - ISP: Conforms. Exposes only the four operations required by payment controllers.
 *   - DIP: Conforms. High-level payment controllers depend on this interface rather than concrete
 *     controllers or DAOs.
 */
/*
 * Coupling:
 *   - Order, PaymentTransaction, OrderResultDTO, HttpSession: Stamp coupling for settlement inputs/outputs;
 *     Data coupling for orderCode lookups.
 * Cohesion: Functional. All operations serve the pending-to-settled order lifecycle for payments.
 */
/** Narrow service contract for pending-order lookup and paid-order settlement. */
public interface IOrderSettlementService {

    /** Returns the unpaid order for QR/payment creation, or throws OrderNotFoundException if absent. */
    Order getRequiredPendingOrder(String orderCode);

    /** Non-throwing lookup used during polling to avoid exception-driven control flow. */
    Optional<Order> findPendingOrder(String orderCode);

    /** Returns the saved result of an already settled order, or throws OrderNotFoundException. */
    OrderResultDTO getSettledOrderResult(String orderCode);

    /**
     * Atomically records the paid order, payment transaction and stock deduction and notifies observers. The
     * pending order and the cart are cleared only after the commit, so a failed commit loses neither of them.
     */
    OrderResultDTO settleOrder(Order order, PaymentTransaction transaction, HttpSession session);
}
