package backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.transaction.TransactionSystemException;

import backend.controls.ApiExceptionHandler;
import backend.daos.OrderDAO;
import backend.daos.PaymentTransactionDAO;
import backend.daos.ProductDAO;
import backend.dto.ErrorResponse;
import backend.dto.OrderResultDTO;
import backend.entities.cart.Cart;
import backend.entities.order.DeliveryInfo;
import backend.entities.order.Order;
import backend.entities.order.OrderItem;
import backend.entities.order.PaymentTransaction;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.exceptions.AimsException;
import backend.exceptions.InvalidPaymentRequestException;
import backend.exceptions.InvalidSearchCriteriaException;
import backend.exceptions.OrderNotFoundException;
import backend.exceptions.PaymentException;
import backend.services.productmanage.ITransactionExecutor;

@ExtendWith(MockitoExtension.class)
class OrderSettlementServiceTest {

    private static final String CODE = "AIMS261219XYZ";

    @Mock
    private OrderDAO orderDAO;
    @Mock
    private PaymentTransactionDAO paymentTransactionDAO;
    @Mock
    private ProductDAO productDAO;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private EmailService emailService;

    private PendingOrderStore pendingOrders;
    private OrderSettlementService settlementService;
    private Order order;

    @BeforeEach
    void setUp() {
        pendingOrders = new PendingOrderStore();
        settlementService = settlementService(Supplier::get);
        order = new Order(CODE, List.of(new OrderItem(10, "Refactoring", 2, 100_000, 0.6)),
                new DeliveryInfo("Tran B", "0987654321", "b@example.com", "Hà Nội", "2 Giải Phóng", null));
        order.createInvoice(22_500);
        order.setInvoiceId(99);
        pendingOrders.put(order);
    }

    private OrderSettlementService settlementService(ITransactionExecutor transactions) {
        return new OrderSettlementService(pendingOrders, orderDAO, paymentTransactionDAO, productDAO,
                new CartSessionService(productDAO), transactions, eventPublisher);
    }

    @Test
    @DisplayName("Settlement service persists order, payment and stock, empties session cart, and publishes OrderSettledEvent")
    void settleOrderCoordinatesPersistenceAndNotifiesObservers() {
        PaymentTransaction tx = new PaymentTransaction(PaymentMethod.VIETQR, 242_500, "Thanh toan " + CODE);
        tx.markSuccess("DEMO999", LocalDateTime.of(2026, 12, 19, 15, 0));
        MockHttpSession session = new MockHttpSession();
        Cart cart = new Cart();
        cart.addItem(10, 2);
        session.setAttribute("cart", cart);

        OrderResultDTO result = settlementService.settleOrder(order, tx, session);

        assertEquals(CODE, result.orderCode());
        assertTrue(settlementService.findPendingOrder(CODE).isEmpty());
        assertTrue(cart.snapshot().isEmpty());

        ArgumentCaptor<OrderSettledEvent> eventCaptor = ArgumentCaptor.forClass(OrderSettledEvent.class);
        InOrder orderOfCalls = inOrder(orderDAO, paymentTransactionDAO, productDAO, eventPublisher);
        orderOfCalls.verify(orderDAO).insertOrder(order);
        orderOfCalls.verify(paymentTransactionDAO).insertPayment(tx, 99);
        orderOfCalls.verify(productDAO).decreaseStock(10, 2);
        orderOfCalls.verify(eventPublisher).publishEvent(eventCaptor.capture());

        // Observer Pattern: InvoiceEmailObserver forwards the published event to EmailService.
        InvoiceEmailObserver emailObserver = new InvoiceEmailObserver(emailService);
        emailObserver.onOrderSettled(eventCaptor.getValue());
        verify(emailService).sendInvoiceEmail(order, tx);
    }

    @Test
    @DisplayName("A failed commit keeps the cart and the pending order, so the settlement can be retried")
    void failedCommitKeepsCartAndPendingOrder() {
        PaymentTransaction tx = new PaymentTransaction(PaymentMethod.VIETQR, 242_500, "Thanh toan " + CODE);
        tx.markSuccess("DEMO999", LocalDateTime.of(2026, 12, 19, 15, 0));
        MockHttpSession session = new MockHttpSession();
        Cart cart = new Cart();
        cart.addItem(10, 2);
        session.setAttribute("cart", cart);
        OrderSettlementService failing = settlementService(new ITransactionExecutor() {
            @Override
            public <T> T execute(Supplier<T> action) {
                action.get();
                throw new TransactionSystemException("Commit failed");
            }
        });

        assertThrows(TransactionSystemException.class, () -> failing.settleOrder(order, tx, session));

        assertEquals(2, cart.snapshot().get(10));
        assertTrue(settlementService.findPendingOrder(CODE).isPresent());

        settlementService.settleOrder(order, tx, session);
        assertTrue(cart.snapshot().isEmpty());
        assertTrue(settlementService.findPendingOrder(CODE).isEmpty());
    }

    @Test
    @DisplayName("getRequiredPendingOrder throws OrderNotFoundException when order is missing")
    void getRequiredPendingOrderMissing() {
        assertThrows(OrderNotFoundException.class, () -> settlementService.getRequiredPendingOrder("UNKNOWN"));
    }

    @Test
    @DisplayName("LSP & ApiExceptionHandler: InvalidPaymentRequestException is sibling of PaymentException and preserves details")
    void exceptionHierarchyAndHandler() {
        AimsException invalidReq = new InvalidPaymentRequestException("Mismatched payment ID");
        assertFalse(PaymentException.class.isInstance(invalidReq));

        ApiExceptionHandler handler = new ApiExceptionHandler();
        assertEquals(HttpStatus.BAD_REQUEST, handler.handleAims(invalidReq).getStatusCode());
        assertEquals(HttpStatus.BAD_GATEWAY, handler.handleAims(new PaymentException("Gateway timeout")).getStatusCode());

        ResponseEntity<ErrorResponse> validation = handler.handleAims(new InvalidSearchCriteriaException("Bad filter"));
        assertEquals(HttpStatus.BAD_REQUEST, validation.getStatusCode());
    }
}
