package backend.subsystems.paypal;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import backend.exceptions.PaymentException;
import backend.subsystems.IPaymentCreditCard;
import backend.subsystems.PaymentApproval;
import backend.subsystems.PaymentStatus;
import backend.subsystems.PaymentStatus.PaymentState;
import backend.utils.API;

/*
- Design Pattern (Adapter - GoF Structural, Object Scope):
-   - Role: Adapter translating AIMS's VND-based IPaymentCreditCard Target interface into PayPal's
-     Orders v2 / Payments v2 REST API and OAuth2 token protocol (Adaptee).
-   - Purpose: Isolates PayPal JSON payloads, Bearer authentication, error codes and USD conversion
-     behind IPaymentCreditCard so AIMS business workflows remain independent of PayPal's wire format.
 */
/*
- SOLID (Lab 12 -> Refactored):
-   - SRP: Conforms (fixed). Exchange-rate arithmetic moved to CurrencyConverter.
-   - LSP: Conforms (fixed). capturePayment() and refund() convert USD back to rounded VND via
-     CurrencyConverter, matching IPaymentCreditCard's VND postcondition alongside DemoPayPalSubsystem.
-   - DIP: Conforms (fixed). Uses injected IHttpPoster instead of hard-coding static API.post().
 */
/*
- Coupling:
-   - IPaymentCreditCard: Data coupling. Implements the target interface.
-   - CurrencyConverter, IHttpPoster: Data coupling. Delegates currency conversion and HTTP transport.
-   - PaymentApproval, PaymentStatus, PaymentException: Data coupling.
- Cohesion: Sequential. Obtains an OAuth2 token via IHttpPoster, invokes Orders v2 / Payments v2,
-   and adapts the JSON answer into PaymentApproval or PaymentStatus.
 */
/**
- Object Adapter over the PayPal Orders v2 and Payments v2 REST API (sandbox or live, chosen by baseUrl).
 */
public class PayPalSubsystem implements IPaymentCreditCard {

    private final String baseUrl;
    private final String clientId;
    private final String clientSecret;
    private final CurrencyConverter currencyConverter;
    private final IHttpPoster httpPoster;
    private final ObjectMapper json = new ObjectMapper();

    public PayPalSubsystem(String baseUrl, String clientId, String clientSecret, double vndPerUsd) {
        this(baseUrl, clientId, clientSecret, new CurrencyConverter(vndPerUsd), API::post);
    }

    public PayPalSubsystem(String baseUrl, String clientId, String clientSecret,
            CurrencyConverter currencyConverter, IHttpPoster httpPoster) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.currencyConverter = currencyConverter;
        this.httpPoster = httpPoster;
    }

    @Override
    public PaymentApproval createPayment(String orderCode, int amountVnd, String returnUrl, String cancelUrl) {
        Map<String, Object> body = Map.of(
                "intent", "CAPTURE",
                "purchase_units", List.of(Map.of(
                        "reference_id", orderCode,
                        "description", "AIMS order " + orderCode,
                        "amount", Map.of("currency_code", "USD", "value", convertToUSD(amountVnd).toPlainString()))),
                "application_context", Map.of(
                        "brand_name", "AIMS", "landing_page", "BILLING", "user_action", "PAY_NOW",
                        "shipping_preference", "NO_SHIPPING", "return_url", returnUrl, "cancel_url", cancelUrl));
        JsonNode order = call("/v2/checkout/orders", write(body));
        String approveUrl = null;
        for (JsonNode link : order.path("links")) {
            String rel = link.path("rel").asText();
            if (rel.equals("approve") || rel.equals("payer-action")) {
                approveUrl = link.path("href").asText();
            }
        }
        if (approveUrl == null) {
            throw new PaymentException("PayPal did not return an approval link.");
        }
        return new PaymentApproval(order.path("id").asText(), approveUrl, order.path("status").asText());
    }

    @Override
    public PaymentStatus capturePayment(String paymentId) {
        JsonNode order = call("/v2/checkout/orders/" + paymentId + "/capture", "");
        JsonNode capture = order.path("purchase_units").path(0).path("payments").path("captures").path(0);
        if (!"COMPLETED".equals(capture.path("status").asText())) {
            throw new PaymentException("PayPal did not complete the payment (status "
                    + capture.path("status").asText(order.path("status").asText()) + ").");
        }
        String time = capture.path("create_time").asText(null);
        LocalDateTime paidAt = time == null ? LocalDateTime.now() : OffsetDateTime.parse(time).toLocalDateTime();
        String usdValue = capture.path("amount").path("value").asText();
        int paidVnd = currencyConverter.toVnd(usdValue);
        return new PaymentStatus(PaymentState.PAID, capture.path("id").asText(), paidVnd,
                "PayPal capture " + usdValue + " USD", paidAt);
    }

    @Override
    public PaymentStatus refund(String captureId, int amountVnd) {
        if (amountVnd <= 0) {
            throw new IllegalArgumentException("Refund amount must be positive.");
        }
        BigDecimal usd = convertToUSD(amountVnd);
        Map<String, Object> body = Map.of(
                "amount", Map.of("currency_code", "USD", "value", usd.toPlainString()));
        JsonNode refund = call("/v2/payments/captures/" + captureId + "/refund", write(body));
        String status = refund.path("status").asText();
        if (!"COMPLETED".equals(status)) {
            throw new PaymentException("PayPal did not complete the refund (status "
                    + (status.isEmpty() ? "unknown" : status) + ").");
        }
        String time = refund.path("create_time").asText(null);
        LocalDateTime refundedAt = time == null ? LocalDateTime.now() : OffsetDateTime.parse(time).toLocalDateTime();
        // fall back to requested USD amount if the response omits it
        String usdValue = refund.path("amount").path("value").asText(usd.toPlainString());
        int refundedVnd = currencyConverter.toVnd(usdValue);
        return new PaymentStatus(PaymentState.REFUNDED, refund.path("id").asText(), refundedVnd,
                "PayPal refund " + usdValue + " USD", refundedAt);
    }

    BigDecimal convertToUSD(int amountVnd) {
        return currencyConverter.toUsd(amountVnd);
    }

    private JsonNode call(String path, String body) {
        try {
            API.Response response = httpPoster.post(baseUrl + path, Map.of(
                    "Authorization", "Bearer " + getAccessToken(), "Content-Type", "application/json"), body);
            if (!response.ok()) {
                throw mapException(response);
            }
            return json.readTree(response.body());
        } catch (IOException e) {
            throw new PaymentException("Cannot reach PayPal: " + e.getMessage());
        }
    }

    private String getAccessToken() throws IOException {
        String basic = Base64.getEncoder().encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));
        API.Response response = httpPoster.post(baseUrl + "/v1/oauth2/token", Map.of("Authorization", "Basic " + basic,
                "Content-Type", "application/x-www-form-urlencoded"), "grant_type=client_credentials");
        if (!response.ok()) {
            throw new PaymentException("PayPal refused the client id or secret.");
        }
        return json.readTree(response.body()).path("access_token").asText();
    }

    private PaymentException mapException(API.Response response) throws IOException {
        JsonNode error = json.readTree(response.body());
        String issue = error.path("details").path(0).path("issue").asText("");
        if (issue.equals("INSTRUMENT_DECLINED")) {
            return new PaymentException("The card was declined. Please use another card.");
        }
        if (issue.equals("ORDER_NOT_APPROVED")) {
            return new PaymentException("The payment was not approved on PayPal.");
        }
        return new PaymentException("PayPal error: " + error.path("message").asText(error.path("name").asText("unknown")));
    }

    private String write(Object body) {
        try {
            return json.writeValueAsString(body);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}