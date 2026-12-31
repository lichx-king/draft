package backend.subsystems.vietqr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import backend.exceptions.PaymentException;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.subsystems.QRCode;

/*
 * Testing strategy for DemoVietQRSubsystem (black-box, equivalence partitioning).
 *
 * order code: never issued | issued
 * payment:    not yet paid (PENDING) | marked paid (PAID)
 *
 * Expiry after 15 minutes depends on the clock, so only the expiresAt value is checked.
 */
class DemoVietQRSubsystemTest {

    private static final String CODE = "AIMS251114ABC";

    private DemoVietQRSubsystem gateway;

    @BeforeEach
    void setUp() {
        gateway = new DemoVietQRSubsystem();
    }

    // covers order code = never issued, for checkPaymentStatus()
    @Test
    @DisplayName("UT016 checking an order without a QR code throws PaymentException")
    void ut016_statusWithoutQR() {
        assertThrows(PaymentException.class, () -> gateway.checkPaymentStatus(CODE, 132_500));
    }

    // covers order code = issued, payment = not yet paid
    @Test
    @DisplayName("UT017 a new QR code is PENDING and expires 15 minutes later")
    void ut017_newQRIsPending() {
        LocalDateTime before = LocalDateTime.now();
        QRCode qr = gateway.generateQRCode(CODE, 132_500, "Thanh toan " + CODE);

        assertEquals(CODE, qr.orderCode());
        assertEquals(132_500, qr.amount());
        assertTrue(qr.qrData().contains(CODE) && qr.qrData().contains("132500"));
        assertNotNull(qr.transactionId());
        assertFalse(qr.expiresAt().isBefore(before.plusMinutes(15)));
        assertFalse(qr.expiresAt().isAfter(LocalDateTime.now().plusMinutes(15)));
        assertEquals(PaymentState.PENDING, gateway.checkPaymentStatus(CODE, 132_500).state());
    }

    // covers order code = issued, payment = marked paid
    @Test
    @DisplayName("UT018 after markPaid the status is PAID with the QR's transaction id and amount")
    void ut018_markPaidThenPaid() {
        QRCode qr = gateway.generateQRCode(CODE, 132_500, "Thanh toan " + CODE);

        gateway.markPaid(CODE);
        PaymentStatus status = gateway.checkPaymentStatus(CODE, 132_500);

        assertEquals(PaymentState.PAID, status.state());
        assertEquals(qr.transactionId(), status.transactionId());
        assertEquals(132_500, status.amount());
        assertEquals("Thanh toan " + CODE, status.content());
        assertNotNull(status.paidAt());
    }

    // covers order code = never issued, for markPaid()
    @Test
    @DisplayName("UT019 markPaid for an order without a QR code throws PaymentException")
    void ut019_markPaidWithoutQR() {
        assertThrows(PaymentException.class, () -> gateway.markPaid("AIMS000000XXX"));
    }
}
