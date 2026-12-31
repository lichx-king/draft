package backend.subsystems.paypal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import backend.subsystems.PaymentApproval;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.utils.API;

class PayPalSubsystemTest {

    @Test
    @DisplayName("Adapter & LSP: PayPalSubsystem adapts Orders v2 JSON via IHttpPoster and returns VND amount")
    void createAndCaptureAdaptPayPalProtocolAndReturnVnd() {
        IHttpPoster stubPoster = (url, headers, body) -> {
            if (url.endsWith("/v1/oauth2/token")) {
                return new API.Response(200, "{\"access_token\":\"TOK-1\"}");
            }
            if (url.endsWith("/v2/checkout/orders")) {
                return new API.Response(201,
                        "{\"id\":\"PP-ORD-1\",\"status\":\"CREATED\",\"links\":[{\"rel\":\"approve\",\"href\":\"https://paypal.test/approve\"}]}");
            }
            return new API.Response(200,
                    "{\"purchase_units\":[{\"payments\":{\"captures\":[{\"id\":\"CAP-99\",\"status\":\"COMPLETED\",\"create_time\":\"2026-12-25T10:00:00Z\",\"amount\":{\"value\":\"10.00\"}}]}}]}");
        };

        CurrencyConverter converter = new CurrencyConverter(26_000);
        assertEquals(new BigDecimal("10.00"), converter.toUsd(260_000));

        PayPalSubsystem adapter = new PayPalSubsystem("https://api-m.sandbox.paypal.com/", "id", "secret",
                converter, stubPoster);

        PaymentApproval approval = adapter.createPayment("AIMS01", 260_000, "http://ret", "http://can");
        assertEquals("PP-ORD-1", approval.paymentId());
        assertEquals("https://paypal.test/approve", approval.approvalUrl());

        PaymentStatus status = adapter.capturePayment("PP-ORD-1");
        assertEquals(PaymentState.PAID, status.state());
        assertEquals("CAP-99", status.transactionId());
        assertEquals(260_000, status.amount());
    }
}
