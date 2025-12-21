package be.kdg.ipj3.platform.backend.game.order.application.stripe;

import be.kdg.ipj3.platform.backend.common.infrastructure.config.PaymentConfig;
import be.kdg.ipj3.platform.backend.game.order.application.PaymentProvider;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.CheckoutSessionDto;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.PaymentException;
import com.stripe.exception.StripeException;
import com.stripe.param.checkout.SessionCreateParams;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.stripe.model.checkout.Session;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@Primary
@ConditionalOnProperty(
        name = "payment.provider",
        havingValue = "enabled",
        matchIfMissing = true
)
public class StripePaymentService implements PaymentProvider {
    private static final Logger log = LogManager.getLogger(StripePaymentService.class);

    private final String baseUrl;

    public StripePaymentService(PaymentConfig paymentConfig) {
        this.baseUrl = paymentConfig.getFrontendBaseUrl();
        log.info("StripePaymentService initialized with frontend base URL: {}", this.baseUrl);
    }


    @Override
    public CheckoutSessionDto createCheckoutSession(Order order, String gameTitle) throws PaymentException {
        String successUrl = baseUrl + "/games/" + URLEncoder.encode(order.getGameId().value().toString(), StandardCharsets.UTF_8)
                + "?orderId=" + URLEncoder.encode(order.getId().id().toString(), StandardCharsets.UTF_8);

        String cancelUrl = baseUrl + "/games/" + URLEncoder.encode(order.getGameId().value().toString(), StandardCharsets.UTF_8)
                + "?orderId=" + URLEncoder.encode(order.getId().id().toString(), StandardCharsets.UTF_8);

        SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                .setQuantity(1L)
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency("eur")
                        .setUnitAmount(order.getPriceAtPurchase().toCents()) // price in cents
                        .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                .setName(gameTitle)
                                .build())
                        .build())
                .build();

        // Build session params
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .putMetadata("orderId", order.getId().id().toString()) // metadata on checkout session
                .addLineItem(lineItem)
                .setPaymentIntentData( // metadata on payment intent
                        SessionCreateParams.PaymentIntentData.builder()
                                .putMetadata("orderId", order.getId().id().toString())
                                .build()
                )

                .build();

        // Create Stripe session
        Session session;
        try{
            session = Session.create(params);
        }
        catch (StripeException e){
            log.error("Error creating Stripe session for order " + order.getId(), e);
            throw new PaymentException("Failed to create payment session", e);
        }

        // Return URL for frontend
        return new CheckoutSessionDto(session.getUrl());
    }

}
