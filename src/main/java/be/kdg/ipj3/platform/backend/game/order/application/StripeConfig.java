package be.kdg.ipj3.platform.backend.game.order.application;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {
    private static final Logger log = LogManager.getLogger(StripeConfig.class);
    @Value("${stripe.secret-key:}")
    private String secretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;

        // Inform user if api key is configured
        if(secretKey == null || secretKey.isEmpty()) {
            log.error("Stripe secret key is not set! Please check your configuration. (see docs/stripe_setup.md)");
        }
        else{
            log.info("Stripe initialized with secret key.", secretKey);
        }
    }
}