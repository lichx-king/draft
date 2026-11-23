package backend.subsystems.paypal;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import backend.subsystems.IPaymentCreditCard;

/** Real PayPal when PAYPAL_CLIENT_ID and PAYPAL_CLIENT_SECRET are set, otherwise the demo gateway. */
@Configuration
public class PayPalConfig {

    @Bean
    public IPaymentCreditCard paymentCreditCard(
            @Value("${aims.paypal.base-url}") String baseUrl,
            @Value("${aims.paypal.client-id}") String clientId,
            @Value("${aims.paypal.client-secret}") String clientSecret,
            @Value("${aims.paypal.vnd-per-usd}") double vndPerUsd) {
        if (clientId.isBlank() || clientSecret.isBlank()) {
            LoggerFactory.getLogger(PayPalConfig.class).info("PayPal keys not set: using the demo card gateway");
            return new DemoPayPalSubsystem();
        }
        return new PayPalSubsystem(baseUrl, clientId, clientSecret, vndPerUsd);
    }
}
