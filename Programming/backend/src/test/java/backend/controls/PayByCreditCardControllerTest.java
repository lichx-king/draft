package backend.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import backend.controls.PayByCreditCardController.CaptureRequest;
import backend.controls.PayByCreditCardController.PaymentApprovalDTO;
import backend.dto.OrderResultDTO;
import backend.dto.PaymentResultDTO;
import backend.entities.order.Invoice;
import backend.entities.order.Order;
import backend.entities.order.PaymentTransaction;
import backend.entities.order.PaymentTransaction.PaymentMethod;
import backend.entities.order.PaymentTransaction.TransactionStatus;
import backend.exceptions.InvalidPaymentRequestException;
import backend.exceptions.OrderNotFoundException;
import backend.exceptions.PaymentException;
import backend.services.IOrderSettlementService;
import backend.services.PayPalPaymentWorkflow;
import backend.subsystems.IPaymentCreditCard;
import backend.subsystems.PaymentApproval;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import jakarta.servlet.http.HttpSession;

/** UC10 Pay order by credit card: unit tests UT080 - UT099 over PayPalPaymentWorkflow (Template Method). */
class PayByCreditCardControllerTest {

    private static final String FRONTEND_URL = "http://localhost:4200";
    private static final String RETURN_URL = "http://localhost:4200/payment/ORD001/credit-card?paypal=return";
    private static final String CANCEL_URL = "http://localhost:4200/payment/ORD001/credit-card?paypal=cancel";
    private static final int INVOICE_TOTAL = 500000;
    private static final LocalDateTime PAID_AT = LocalDateTime.of(2026, 11, 16, 10, 30);

    private IPaymentCreditCard gateway;
    private IOrderSettlementService orderSettlement;
    private HttpSession session;
    private Order order;
    private OrderResultDTO orderResult;
    private PayPalPaymentWorkflow workflow;
    private PayByCreditCardController controller;

    @BeforeEach
    void setUp() {
        gateway = mock(IPaymentCreditCard.class);
        orderSettlement = mock(IOrderSettlementService.class);
        session = mock(HttpSession.class);
        orderResult = mock(OrderResultDTO.class);
        order = orderWithCodeAndTotal("ORD001", INVOICE_TOTAL);
        workflow = new PayPalPaymentWorkflow(orderSettlement, gateway);
        controller = new PayByCreditCardController(workflow, FRONTEND_URL);
    }

    private static Order orderWithCodeAndTotal(String code, int total) {
        Order o = mock(Order.class);
        when(o.getOrderCode()).thenReturn(code);
        when(o.getInvoice()).thenReturn(new Invoice(0, 0, 0, 0, total));
        return o;
    }

    private void gatewayCreates(String paymentId) {
        when(gateway.createPayment(anyString(), anyInt(), anyString(), anyString()))
                .thenReturn(new PaymentApproval(paymentId, "https://paypal/approve", "CREATED"));
    }

    private static PaymentStatus paid(String transactionId, int amount) {
        return new PaymentStatus(PaymentState.PAID, transactionId, amount, "ORD001", PAID_AT);
    }

    @Nested
    @DisplayName("US080 createPayment()")
    class CreatePayment {

        @BeforeEach
        void pendingOrder() {
            when(orderSettlement.getRequiredPendingOrder("ORD001")).thenReturn(order);
        }

        @Test
        @DisplayName("UT080 Create payment for valid pending order")
        void ut0080() {
            gatewayCreates("PAY-1");
            when(gateway.isDemo()).thenReturn(false);

            PaymentApprovalDTO dto = controller.createPayment("ORD001");

            assertEquals("PAY-1", dto.paymentId());
            assertEquals("https://paypal/approve", dto.approvalUrl());
            assertFalse(dto.demo());
        }

        @Test
        @DisplayName("UT081 Send invoice total to gateway")
        void ut0081() {
            gatewayCreates("PAY-1");

            controller.createPayment("ORD001");

            verify(gateway).createPayment(eq("ORD001"), eq(INVOICE_TOTAL), anyString(), anyString());
        }

        @Test
        @DisplayName("UT082 Build return and cancel URLs")
        void ut0082() {
            gatewayCreates("PAY-1");

            controller.createPayment("ORD001");

            verify(gateway).createPayment("ORD001", INVOICE_TOTAL, RETURN_URL, CANCEL_URL);
        }

        @Test
        @DisplayName("UT083 Remove trailing slash in frontend URL")
        void ut0083() {
            controller = new PayByCreditCardController(workflow, "http://localhost:4200/");
            gatewayCreates("PAY-1");

            controller.createPayment("ORD001");

            verify(gateway).createPayment("ORD001", INVOICE_TOTAL, RETURN_URL, CANCEL_URL);
        }

        @Test
        @DisplayName("UT084 Create payment with demo gateway")
        void ut0084() {
            when(gateway.createPayment(anyString(), anyInt(), anyString(), anyString()))
                    .thenReturn(new PaymentApproval("DEMO-1", null, "CREATED"));
            when(gateway.isDemo()).thenReturn(true);

            PaymentApprovalDTO dto = controller.createPayment("ORD001");

            assertEquals("DEMO-1", dto.paymentId());
            assertNull(dto.approvalUrl());
            assertTrue(dto.demo());
        }

        @Test
        @DisplayName("UT085 Reject order not found")
        void ut0085() {
            when(orderSettlement.getRequiredPendingOrder("XXX")).thenThrow(new OrderNotFoundException("XXX"));

            assertThrows(OrderNotFoundException.class, () -> controller.createPayment("XXX"));
            verify(gateway, never()).createPayment(any(), anyInt(), any(), any());
        }

        @Test
        @DisplayName("UT086 Handle gateway create failure")
        void ut0086() {
            when(orderSettlement.findPendingOrder("ORD001")).thenReturn(Optional.of(order));
            when(gateway.createPayment(anyString(), anyInt(), anyString(), anyString()))
                    .thenThrow(new PaymentException("PayPal is not available."));

            assertThrows(PaymentException.class, () -> controller.createPayment("ORD001"));
            assertThrows(InvalidPaymentRequestException.class,
                    () -> controller.capturePayment("ORD001", new CaptureRequest("PAY-1"), session));
        }

        @Test
        @DisplayName("UT087 Create payment twice replaces old payment")
        void ut0087() {
            when(orderSettlement.findPendingOrder("ORD001")).thenReturn(Optional.of(order));
            when(gateway.createPayment(anyString(), anyInt(), anyString(), anyString()))
                    .thenReturn(new PaymentApproval("PAY-1", "https://paypal/approve", "CREATED"))
                    .thenReturn(new PaymentApproval("PAY-2", "https://paypal/approve", "CREATED"));
            when(gateway.capturePayment("PAY-2")).thenReturn(paid("TX-9", INVOICE_TOTAL));
            when(orderSettlement.settleOrder(eq(order), any(), eq(session))).thenReturn(orderResult);

            controller.createPayment("ORD001");
            controller.createPayment("ORD001");

            assertThrows(InvalidPaymentRequestException.class,
                    () -> controller.capturePayment("ORD001", new CaptureRequest("PAY-1"), session));
            assertEquals(PaymentState.PAID,
                    controller.capturePayment("ORD001", new CaptureRequest("PAY-2"), session).state());
        }
    }

    @Nested
    @DisplayName("US081 capturePayment()")
    class CapturePayment {

        private void createdPay1() {
            when(orderSettlement.getRequiredPendingOrder("ORD001")).thenReturn(order);
            when(orderSettlement.findPendingOrder("ORD001")).thenReturn(Optional.of(order));
            gatewayCreates("PAY-1");
            controller.createPayment("ORD001");
        }

        private PaymentResultDTO capture(String orderCode, String paymentId) {
            return controller.capturePayment(orderCode, new CaptureRequest(paymentId), session);
        }

        @Test
        @DisplayName("UT088 Capture valid payment")
        void ut0088() {
            createdPay1();
            when(gateway.capturePayment("PAY-1")).thenReturn(paid("TX-9", INVOICE_TOTAL));
            when(orderSettlement.settleOrder(eq(order), any(), eq(session))).thenReturn(orderResult);

            PaymentResultDTO result = capture("ORD001", "PAY-1");

            assertEquals(PaymentState.PAID, result.state());
            assertSame(orderResult, result.order());
        }

        @Test
        @DisplayName("UT089 Record correct payment transaction")
        void ut0089() {
            createdPay1();
            when(gateway.capturePayment("PAY-1")).thenReturn(paid("TX-9", INVOICE_TOTAL));

            capture("ORD001", "PAY-1");

            ArgumentCaptor<PaymentTransaction> tx = ArgumentCaptor.forClass(PaymentTransaction.class);
            verify(orderSettlement).settleOrder(eq(order), tx.capture(), eq(session));
            assertEquals(PaymentMethod.PAYPAL, tx.getValue().getMethod());
            assertEquals(INVOICE_TOTAL, tx.getValue().getAmount());
            assertEquals("TX-9", tx.getValue().getGatewayTransactionId());
            assertEquals("ORD001", tx.getValue().getContent());
            assertEquals(PAID_AT, tx.getValue().getTransactionDatetime());
            assertEquals(TransactionStatus.SUCCESS, tx.getValue().getStatus());
        }

        @Test
        @DisplayName("UT090 Empty cart after successful payment")
        void ut0090() {
            createdPay1();
            when(gateway.capturePayment("PAY-1")).thenReturn(paid("TX-9", INVOICE_TOTAL));

            capture("ORD001", "PAY-1");

            verify(orderSettlement, times(1)).settleOrder(eq(order), any(), eq(session));
        }

        @Test
        @DisplayName("UT091 Use invoice amount, not gateway amount")
        void ut0091() {
            createdPay1();
            when(gateway.capturePayment("PAY-1")).thenReturn(paid("TX-9", 1));

            capture("ORD001", "PAY-1");

            ArgumentCaptor<PaymentTransaction> tx = ArgumentCaptor.forClass(PaymentTransaction.class);
            verify(orderSettlement).settleOrder(eq(order), tx.capture(), eq(session));
            assertEquals(INVOICE_TOTAL, tx.getValue().getAmount());
        }

        @Test
        @DisplayName("UT092 Return result for already paid order")
        void ut0092() {
            createdPay1();
            when(orderSettlement.findPendingOrder("ORD001")).thenReturn(Optional.empty());
            when(orderSettlement.getSettledOrderResult("ORD001")).thenReturn(orderResult);

            PaymentResultDTO result = capture("ORD001", "PAY-1");

            assertEquals(PaymentState.PAID, result.state());
            assertSame(orderResult, result.order());
            verify(gateway, never()).capturePayment(any());
            verify(orderSettlement, never()).settleOrder(any(), any(), any());
        }

        @Test
        @DisplayName("UT093 Reject missing payment id")
        void ut0093() {
            createdPay1();

            assertThrows(InvalidPaymentRequestException.class, () -> capture("ORD001", null));
            verify(gateway, never()).capturePayment(any());
        }

        @Test
        @DisplayName("UT094 Reject unknown payment id")
        void ut0094() {
            createdPay1();

            assertThrows(InvalidPaymentRequestException.class, () -> capture("ORD001", "PAY-X"));
            verify(gateway, never()).capturePayment(any());
        }

        @Test
        @DisplayName("UT095 Reject capture before create payment")
        void ut0095() {
            when(orderSettlement.findPendingOrder("ORD001")).thenReturn(Optional.of(order));

            assertThrows(InvalidPaymentRequestException.class, () -> capture("ORD001", "PAY-1"));
        }

        @Test
        @DisplayName("UT096 Reject payment id of another order")
        void ut0096() {
            Order order2 = orderWithCodeAndTotal("ORD002", 300000);
            when(orderSettlement.getRequiredPendingOrder("ORD001")).thenReturn(order);
            when(orderSettlement.getRequiredPendingOrder("ORD002")).thenReturn(order2);
            when(orderSettlement.findPendingOrder("ORD002")).thenReturn(Optional.of(order2));
            when(gateway.createPayment(anyString(), anyInt(), anyString(), anyString()))
                    .thenReturn(new PaymentApproval("PAY-1", "https://paypal/approve", "CREATED"))
                    .thenReturn(new PaymentApproval("PAY-2", "https://paypal/approve", "CREATED"));
            controller.createPayment("ORD001");
            controller.createPayment("ORD002");

            assertThrows(InvalidPaymentRequestException.class, () -> capture("ORD002", "PAY-1"));
            verify(orderSettlement, never()).settleOrder(eq(order2), any(), any());
        }

        @Test
        @DisplayName("UT097 Handle gateway capture failure")
        void ut0097() {
            createdPay1();
            when(gateway.capturePayment("PAY-1"))
                    .thenThrow(new PaymentException("Card was declined."))
                    .thenReturn(paid("TX-9", INVOICE_TOTAL));

            assertThrows(PaymentException.class, () -> capture("ORD001", "PAY-1"));
            verify(orderSettlement, never()).settleOrder(any(), any(), any());
            // The payment id is kept, so the customer can retry.
            assertEquals(PaymentState.PAID, capture("ORD001", "PAY-1").state());
        }

        @Test
        @DisplayName("UT098 Handle order recording failure")
        void ut0098() {
            createdPay1();
            when(gateway.capturePayment("PAY-1")).thenReturn(paid("TX-9", INVOICE_TOTAL));
            when(orderSettlement.settleOrder(eq(order), any(), eq(session)))
                    .thenThrow(new RuntimeException("Database is down."));

            assertThrows(RuntimeException.class, () -> capture("ORD001", "PAY-1"));
        }

        @Test
        @DisplayName("UT099 Reject capture not paid")
        void ut0099() {
            createdPay1();
            when(gateway.capturePayment("PAY-1")).thenReturn(PaymentStatus.of(PaymentState.PENDING));

            assertThrows(PaymentException.class, () -> capture("ORD001", "PAY-1"));
            verify(orderSettlement, never()).settleOrder(any(), any(), any());
        }
    }
}
