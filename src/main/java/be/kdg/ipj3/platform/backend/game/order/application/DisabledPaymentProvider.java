package be.kdg.ipj3.platform.backend.game.order.application;

import be.kdg.ipj3.platform.backend.common.infrastructure.config.PaymentConfig;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.CheckoutSessionDto;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@ConditionalOnProperty(
        name = "payment.provider",
        havingValue = "disabled"
)
public class DisabledPaymentProvider implements PaymentProvider {
    private static final Logger log = LogManager.getLogger(DisabledPaymentProvider.class);


    @PostConstruct
    public void init() {
        log.fatal("⚠️⚠️⚠️ Payment provider is DISABLED. All orders will be automatically marked as PAID! ⚠️⚠️⚠️");
    }

    private String baseUrl;

    public DisabledPaymentProvider(PaymentConfig paymentConfig) {
        this.baseUrl = paymentConfig.getFrontendBaseUrl();
    }

    @Override
    public CheckoutSessionDto createCheckoutSession(Order order, String gameTitle) {
        log.warn("Payment provider is DISABLED. Automatically marking order {} as paid.", order.getId());
        String redirectUrl = baseUrl + "/games/" + URLEncoder.encode(order.getGameId().value().toString(), StandardCharsets.UTF_8)
                + "?orderId=" + URLEncoder.encode(order.getId().id().toString(), StandardCharsets.UTF_8);

        // frontend can immediately redirect
        return new CheckoutSessionDto(redirectUrl);
    }
}