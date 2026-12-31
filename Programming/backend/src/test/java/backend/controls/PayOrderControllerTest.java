package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

import backend.controls.PayOrderController.QRCodeDTO;
import backend.dto.OrderResultDTO;
import backend.dto.PaymentResultDTO;
import backend.entities.order.DeliveryInfo;
import backend.entities.order.Order;
import backend.entities.order.OrderItem;
import backend.entities.order.PaymentTransaction;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.entities.order.PaymentTransaction.TransactionStatus;
import backend.exceptions.PaymentException;
import backend.services.IOrderSettlementService;
import backend.services.VietQRPaymentWorkflow;
import backend.subsystems.IPaymentQRCode;
import backend.subsystems.IPaymentQRSimulator;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.subsystems.QRCode;

/*
 * Testing strategy for PayOrderController, VietQRPaymentWorkflow and VietQRDemoController
 * (black-box, equivalence partitioning).
 */
@ExtendWith(MockitoExtension.class)
class PayOrderControllerTest {

    private static final String CODE = "AIMS251114ABC";
    private static final LocalDateTime PAID_AT = LocalDateTime.of(2026, 11, 14, 10, 30);

    @Mock
    private IPaymentQRCode gateway;
    @Mock
    private IOrderSettlementService orderSettlement;

    private PayOrderController controller;
    private Order order;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        controller = new PayOrderController(new VietQRPaymentWorkflow(orderSettlement, gateway));
        // 2 x 50,000 VND + 10% VAT + 22,500 shipping = 132,500 VND
        order = new Order(CODE, List.of(new OrderItem(1, "Clean Code", 2, 50_000, 0.5)),
                new DeliveryInfo("Nguyen Van A", "0912345678", "a@example.com", "Hà Nội", "1 Đại Cồ Việt", null));
        order.createInvoice(22_500);
        session = new MockHttpSession();
    }

    private void orderIsPending() {
        when(orderSettlement.findPendingOrder(CODE)).thenReturn(Optional.of(order));
    }

    private PaymentStatus paid(int amount) {
        return new PaymentStatus(PaymentState.PAID, "DEMO123", amount, "Thanh toan " + CODE, PAID_AT);
    }

    @Test
    @DisplayName("UT009 status PENDING is returned as is and the order is not recorded")
    void ut009_pending() {
        orderIsPending();
        when(gateway.checkPaymentStatus(CODE, 132_500)).thenReturn(PaymentStatus.of(PaymentState.PENDING));

        PaymentResultDTO result = controller.checkPaymentStatus(CODE, session);

        assertEquals(PaymentState.PENDING, result.state());
        assertNull(result.order());
        verify(orderSettlement, never()).settleOrder(any(), any(), any());
    }

    @Test
    @DisplayName("UT010 status EXPIRED is returned as is and the order is not recorded")
    void ut010_expired() {
        orderIsPending();
        when(gateway.checkPaymentStatus(CODE, 132_500)).thenReturn(PaymentStatus.of(PaymentState.EXPIRED));

        PaymentResultDTO result = controller.checkPaymentStatus(CODE, session);

        assertEquals(PaymentState.EXPIRED, result.state());
        assertNull(result.order());
        verify(orderSettlement, never()).settleOrder(any(), any(), any());
    }

    @Test
    @DisplayName("UT011 status PAID with the right amount records the order and empties the cart")
    void ut011_paidRecordsOrder() {
        orderIsPending();
        when(gateway.checkPaymentStatus(CODE, 132_500)).thenReturn(paid(132_500));
        OrderResultDTO saved = OrderResultDTO.of(order, null);
        when(orderSettlement.settleOrder(any(), any(), any())).thenReturn(saved);

        PaymentResultDTO result = controller.checkPaymentStatus(CODE, session);

        assertEquals(PaymentState.PAID, result.state());
        assertSame(saved, result.order());
        ArgumentCaptor<PaymentTransaction> transaction = ArgumentCaptor.forClass(PaymentTransaction.class);
        verify(orderSettlement).settleOrder(same(order), transaction.capture(), same(session));
        assertEquals(PaymentMethod.VIETQR, transaction.getValue().getMethod());
        assertEquals(TransactionStatus.SUCCESS, transaction.getValue().getStatus());
        assertEquals(132_500, transaction.getValue().getAmount());
        assertEquals("DEMO123", transaction.getValue().getGatewayTransactionId());
        assertEquals(PAID_AT, transaction.getValue().getTransactionDatetime());
    }

    @Test
    @DisplayName("UT012 status PAID with a different amount throws PaymentException and records nothing")
    void ut012_paidWrongAmount() {
        orderIsPending();
        when(gateway.checkPaymentStatus(CODE, 132_500)).thenReturn(paid(100_000));

        PaymentException e = assertThrows(PaymentException.class, () -> controller.checkPaymentStatus(CODE, session));

        assertTrue(e.getMessage().contains("100000"));
        verify(orderSettlement, never()).settleOrder(any(), any(), any());
    }

    @Test
    @DisplayName("UT013 an order already recorded answers PAID from the database without asking the gateway")
    void ut013_alreadyRecorded() {
        when(orderSettlement.findPendingOrder(CODE)).thenReturn(Optional.empty());
        OrderResultDTO saved = OrderResultDTO.of(order, null);
        when(orderSettlement.getSettledOrderResult(CODE)).thenReturn(saved);

        PaymentResultDTO result = controller.checkPaymentStatus(CODE, session);

        assertEquals(PaymentState.PAID, result.state());
        assertSame(saved, result.order());
        verify(gateway, never()).checkPaymentStatus(anyString(), anyInt());
        verify(orderSettlement, never()).settleOrder(any(), any(), any());
    }

    @Test
    @DisplayName("UT014 generateQRCode asks the gateway for the invoice total with content 'Thanh toan <code>'")
    void ut014_generateQRCode() {
        when(orderSettlement.getRequiredPendingOrder(CODE)).thenReturn(order);
        LocalDateTime expiresAt = PAID_AT.plusMinutes(15);
        when(gateway.generateQRCode(CODE, 132_500, "Thanh toan " + CODE))
                .thenReturn(new QRCode(CODE, 132_500, "Thanh toan " + CODE, "QRDATA", null, "T1", expiresAt));
        when(gateway.isDemo()).thenReturn(true);

        QRCodeDTO qr = controller.generateQRCode(CODE);

        assertEquals(CODE, qr.orderCode());
        assertEquals(132_500, qr.amount());
        assertEquals("Thanh toan " + CODE, qr.content());
        assertEquals("QRDATA", qr.qrData());
        assertEquals(expiresAt, qr.expiresAt());
        assertTrue(qr.demo());
    }

    @Test
    @DisplayName("UT015 demoPay is refused when no demo simulator strategy is active")
    void ut015_demoPayRealGateway() {
        VietQRDemoController demoController = new VietQRDemoController(Optional.empty());
        assertThrows(PaymentException.class, () -> demoController.demoPay(CODE));
    }

    @Test
    @DisplayName("demoPay delegates to IPaymentQRSimulator when demo strategy is active")
    void demoPayActiveSimulator() {
        IPaymentQRSimulator simulator = mock(IPaymentQRSimulator.class);
        VietQRDemoController demoController = new VietQRDemoController(Optional.of(simulator));

        demoController.demoPay(CODE);

        verify(simulator).markPaid(CODE);
    }
}
