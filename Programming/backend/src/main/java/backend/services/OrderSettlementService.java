package backend.services;

import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import backend.daos.IProductStockUpdater;
import backend.daos.OrderDAO;
import backend.daos.PaymentTransactionDAO;
import backend.dto.OrderResultDTO;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;
import backend.exceptions.OrderNotFoundException;
import backend.services.productmanage.ITransactionExecutor;
import jakarta.servlet.http.HttpSession;

/*
 * Design Pattern (Observer - GoF Behavioral, ConcreteSubject):
 *   - Observer Subject Role: Publishes OrderSettledEvent via ApplicationEventPublisher once the paid
 *     order, payment transaction and stock deduction are recorded, allowing decoupled observers (such as
 *     InvoiceEmailObserver) to react in TransactionPhase.AFTER_COMMIT without coupling non-database side
 *     effects into the core settlement transaction.
 */
/*
 * SOLID:
 *   - SRP: Conforms. Coordinates paid-order persistence in one dedicated service instead of duplicating
 *     it across PlaceOrderController, PayOrderController and PayByCreditCardController.
 *   - OCP: Conforms. New post-payment side effects subscribe to OrderSettledEvent without modifying
 *     settleOrder().
 *   - ISP: Conforms. Consumed through IOrderSettlementService and uses the narrow IProductStockUpdater
 *     rather than the 15-method ProductDAO.
 *   - DIP: Improved. The stock, the cart and the transaction are reached through interfaces;
 *     PendingOrderStore, OrderDAO and PaymentTransactionDAO are still concrete classes.
 */
/*
 * Coupling:
 *   - PendingOrderStore: Data coupling. Looks up and removes unpaid orders by orderCode.
 *   - OrderDAO, PaymentTransactionDAO: Stamp coupling for insertOrder/insertPayment; Data coupling for queries.
 *   - IProductStockUpdater: Data coupling. decreaseStock() takes productId and quantity.
 *   - ICartSessionService, HttpSession: Stamp coupling. Passes the session to emptyCart() after the commit.
 *   - ITransactionExecutor: Data coupling. Runs the database steps in one transaction.
 *   - ApplicationEventPublisher, OrderSettledEvent: Stamp coupling. Publishes the settled order and transaction.
 * Cohesion: Sequential. Each step in recordPaidOrder() feeds the persisted state required by the next step.
 */
/** Service coordinating atomic order settlement and notifying post-settlement observers. */
@Service
public class OrderSettlementService implements IOrderSettlementService {

    private final PendingOrderStore pendingOrders;
    private final OrderDAO orderDAO;
    private final PaymentTransactionDAO paymentTransactionDAO;
    private final IProductStockUpdater stockUpdater;
    private final ICartSessionService cartSession;
    private final ITransactionExecutor transactions;
    private final ApplicationEventPublisher eventPublisher;

    public OrderSettlementService(PendingOrderStore pendingOrders, OrderDAO orderDAO,
            PaymentTransactionDAO paymentTransactionDAO, IProductStockUpdater stockUpdater,
            ICartSessionService cartSession, ITransactionExecutor transactions,
            ApplicationEventPublisher eventPublisher) {
        this.pendingOrders = pendingOrders;
        this.orderDAO = orderDAO;
        this.paymentTransactionDAO = paymentTransactionDAO;
        this.stockUpdater = stockUpdater;
        this.cartSession = cartSession;
        this.transactions = transactions;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Order getRequiredPendingOrder(String orderCode) {
        return pendingOrders.find(orderCode).orElseThrow(() -> new OrderNotFoundException(orderCode));
    }

    @Override
    public Optional<Order> findPendingOrder(String orderCode) {
        return pendingOrders.find(orderCode);
    }

    @Override
    public OrderResultDTO getSettledOrderResult(String orderCode) {
        Order order = orderDAO.findByCode(orderCode).orElseThrow(() -> new OrderNotFoundException(orderCode));
        return OrderResultDTO.of(order, paymentTransactionDAO.findSuccessfulPayment(order.getInvoiceId()).orElse(null));
    }

    @Override
    public OrderResultDTO settleOrder(Order order, PaymentTransaction transaction, HttpSession session) {
        OrderResultDTO result = transactions.execute(() -> recordPaidOrder(order, transaction));
        // A rollback cannot restore objects in memory, so they are cleared only after the commit.
        pendingOrders.remove(order.getOrderCode());
        cartSession.emptyCart(session);
        return result;
    }

    /** The database steps; all of them are committed together or not at all. */
    private OrderResultDTO recordPaidOrder(Order order, PaymentTransaction transaction) {
        order.markPaid();
        orderDAO.insertOrder(order);
        paymentTransactionDAO.insertPayment(transaction, order.getInvoiceId());
        order.getItems().forEach(item -> stockUpdater.decreaseStock(item.productId(), item.quantity()));
        // Observer Pattern: notify decoupled post-settlement listeners (e.g. InvoiceEmailObserver AFTER_COMMIT).
        eventPublisher.publishEvent(new OrderSettledEvent(order, transaction));
        return OrderResultDTO.of(order, transaction);
    }
}
